package com.chancla.chancla_lite_auth.service.impl;

import com.chancla.chancla_lite_auth.dto.request.ProductoRequest;
import com.chancla.chancla_lite_auth.dto.response.ProductoResponse;
import com.chancla.chancla_lite_auth.entity.CategoriaEntity;
import com.chancla.chancla_lite_auth.entity.MovimientoInventarioEntity;
import com.chancla.chancla_lite_auth.entity.ProductoTallaEntity;
import com.chancla.chancla_lite_auth.entity.ProductoEntity;
import com.chancla.chancla_lite_auth.enums.TipoMovimiento;
import com.chancla.chancla_lite_auth.mapper.ProductoMapper;
import com.chancla.chancla_lite_auth.repository.CategoriaRepository;
import com.chancla.chancla_lite_auth.repository.DetalleVentaRepository;
import com.chancla.chancla_lite_auth.repository.MovimientoInventarioRepository;
import com.chancla.chancla_lite_auth.repository.ProductoTallaRepository;
import com.chancla.chancla_lite_auth.repository.ProductoRepository;
import com.chancla.chancla_lite_auth.service.AuditoriaService;
import com.chancla.chancla_lite_auth.service.ConfiguracionInventarioService;
import com.chancla.chancla_lite_auth.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final ProductoTallaRepository productoTallaRepository;
    private final AuditoriaService auditoriaService;
    private final ConfiguracionInventarioService configuracionInventarioService;
    private final ProductoMapper productoMapper;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository,
                               CategoriaRepository categoriaRepository,
                               DetalleVentaRepository detalleVentaRepository,
                               MovimientoInventarioRepository movimientoInventarioRepository,
                               ProductoTallaRepository productoTallaRepository,
                               AuditoriaService auditoriaService,
                               ConfiguracionInventarioService configuracionInventarioService,
                               ProductoMapper productoMapper) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
        this.productoTallaRepository = productoTallaRepository;
        this.auditoriaService = auditoriaService;
        this.configuracionInventarioService = configuracionInventarioService;
        this.productoMapper = productoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> obtenerTodos() {
        return productoMapper.toResponseList(productoRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return productoMapper.toResponse(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorReferencia(String referencia) {
        ProductoEntity producto = productoRepository.findByReferenciaIgnoreCase(referencia)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con referencia: " + referencia));
        return productoMapper.toResponse(producto);
    }

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        if (productoRepository.existsByReferenciaIgnoreCase(request.getReferencia())) {
            throw new RuntimeException("Ya existe un producto con la referencia: " + request.getReferencia());
        }

        CategoriaEntity categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + request.getCategoriaId()));

        boolean cargaCerrada = configuracionInventarioService.isCargaInicialCerrada();
        if (cargaCerrada && request.getStockActual() != null && request.getStockActual() > 0) {
            throw new RuntimeException("La carga inicial de inventario ya está cerrada. Registra el stock mediante el módulo Compras.");
        }

        ProductoEntity nuevoProducto = productoMapper.toEntity(request);
        nuevoProducto.setCategoria(categoria);

        aplicarTallas(nuevoProducto, request.getTallas(), cargaCerrada, request.getStockActual());

        ProductoEntity productoGuardado = productoRepository.save(nuevoProducto);

        // El stock inicial de un producto nuevo se registra como ENTRADA sin
        // referencia de compra y con esCompra = false: suma a la inversión en
        // mercancía (cargue inicial), pero NO descuenta de la caja y NO se
        // confunde con una compra registrada en el módulo Compras.
        if (!cargaCerrada) {
            if (productoGuardado.getTallas().isEmpty()) {
                registrarMovimiento(productoGuardado, null, TipoMovimiento.ENTRADA,
                        productoGuardado.getStockActual(), productoGuardado.getPrecioCompra(),
                        false, "Alta de producto - stock inicial");
            } else {
                for (ProductoTallaEntity variante : productoGuardado.getTallas()) {
                    if (Boolean.TRUE.equals(variante.getActivo())) {
                        registrarMovimiento(productoGuardado, variante, TipoMovimiento.ENTRADA,
                                variante.getStockActual(), productoGuardado.getPrecioCompra(),
                                false, "Alta de producto - stock inicial (talla " + variante.getTalla() + ")");
                    }
                }
            }
        }

        // Registro de Auditoría
        String usuarioActual = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        auditoriaService.registrar(usuarioActual, "CREAR", "PRODUCTO", productoGuardado.getId(), 
            "Producto creado: " + productoGuardado.getNombre() + " (Ref: " + productoGuardado.getReferencia() + ")");

        return productoMapper.toResponse(productoGuardado);
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        ProductoEntity productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        // Validar referencia única si cambia
        if (!productoExistente.getReferencia().equalsIgnoreCase(request.getReferencia()) &&
                productoRepository.existsByReferenciaIgnoreCase(request.getReferencia())) {
            throw new RuntimeException("Ya existe otra opción con la referencia: " + request.getReferencia());
        }

        // Validar categoría si cambia
        if (!productoExistente.getCategoria().getId().equals(request.getCategoriaId())) {
            CategoriaEntity nuevaCategoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + request.getCategoriaId()));
            productoExistente.setCategoria(nuevaCategoria);
        }

        Integer stockAnterior = productoExistente.getStockActual() != null ? productoExistente.getStockActual() : 0;

        productoMapper.updateEntityFromRequest(request, productoExistente);
        boolean cargaCerrada = configuracionInventarioService.isCargaInicialCerrada();
        aplicarTallas(productoExistente, request.getTallas(), cargaCerrada,
                request.getStockActual() != null ? request.getStockActual() : stockAnterior);
        ProductoEntity productoActualizado = productoRepository.save(productoExistente);

        // El stock no se ajusta al editar el producto: se gestiona únicamente
        // por el módulo Compras (o por la carga inicial antes del corte).

        // Registro de Auditoría
        String usuarioActual = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        auditoriaService.registrar(usuarioActual, "ACTUALIZAR", "PRODUCTO", productoActualizado.getId(), 
            "Producto actualizado: " + productoActualizado.getNombre() + ". Stock: " + productoActualizado.getStockActual());

        return productoMapper.toResponse(productoActualizado);
    }

    @Override
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado con ID: " + id);
        }

        // Protección: No borrar si hay ventas históricas
        if (detalleVentaRepository.existsByProductoId(id)) {
            throw new RuntimeException("No se puede eliminar el producto porque tiene ventas asociadas. Considere inactivarlo en su lugar.");
        }

        // Protección: No borrar si hay registros de inventario
        if (movimientoInventarioRepository.existsByProductoId(id)) {
            throw new RuntimeException("No se puede eliminar el producto porque tiene movimientos de inventario registrados.");
        }

        productoRepository.deleteById(id);

        // Registro de Auditoría
        String usuarioActual = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        auditoriaService.registrar(usuarioActual, "ELIMINAR", "PRODUCTO", id, "Producto eliminado definitivamente.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorNombre(String nombre) {
        String term = "%" + nombre.toLowerCase() + "%";
        return productoMapper.toResponseList(productoRepository.buscarDinamico(term));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorCategoria(Integer categoriaId) {
        return productoMapper.toResponseList(productoRepository.findByCategoriaId(categoriaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> obtenerStockBajo() {
        // Obtenemos todos los productos activos y delegamos la lógica de stock bajo
        // Implementación segura contra valores nulos
        List<ProductoEntity> productosBase = productoRepository.findAll();
        List<ProductoEntity> bajoStock = productosBase.stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo())) // Protección contra nulos
                .filter(p -> p.getStockActual() != null && p.getStockMinimo() != null)
                .filter(p -> p.getStockActual() <= p.getStockMinimo())
                .toList();
        return productoMapper.toResponseList(bajoStock);
    }

    /**
     * Sincroniza la lista de tallas/variantes del producto.
     * No elimina filas existentes (para no romper ventas o movimientos históricos):
     * las tallas que ya no vienen se marcan como inactivas.
     */
    private void aplicarTallas(ProductoEntity producto,
                               List<ProductoRequest.TallaRequest> tallas,
                               boolean cargaCerrada,
                               Integer stockSolicitado) {
        if (tallas == null || tallas.isEmpty()) {
            // Cliente legado sin variantes: conservar comportamiento anterior.
            if (cargaCerrada) {
                return;
            }
            producto.setStockActual(stockSolicitado != null ? stockSolicitado : 0);
            return;
        }

        List<ProductoTallaEntity> actuales = producto.getTallas();
        Map<Long, ProductoTallaEntity> porId = new HashMap<>();
        Map<String, ProductoTallaEntity> porTalla = new HashMap<>();
        for (ProductoTallaEntity v : actuales) {
            if (v.getId() != null) {
                porId.put(v.getId(), v);
            }
            if (v.getTalla() != null) {
                porTalla.put(v.getTalla().trim().toLowerCase(), v);
            }
        }

        Set<ProductoTallaEntity> usadas = new HashSet<>();
        for (ProductoRequest.TallaRequest tr : tallas) {
            if (tr == null || tr.getTalla() == null || tr.getTalla().isBlank()) {
                continue;
            }
            String nombre = tr.getTalla().trim();
            ProductoTallaEntity variante = tr.getId() != null ? porId.get(tr.getId()) : null;
            if (variante == null) {
                variante = porTalla.get(nombre.toLowerCase());
            }
            if (variante == null || usadas.contains(variante)) {
                variante = new ProductoTallaEntity();
                variante.setProducto(producto);
                actuales.add(variante);
                porTalla.put(nombre.toLowerCase(), variante);
            }

            variante.setTalla(nombre);
            variante.setStockMinimo(tr.getStockMinimo() != null ? tr.getStockMinimo() : 0);
            variante.setActivo(tr.getActivo() == null || tr.getActivo());
            if (!cargaCerrada) {
                variante.setStockActual(tr.getStockActual() != null ? tr.getStockActual() : 0);
            } else if (variante.getId() == null) {
                variante.setStockActual(0);
            }
            usadas.add(variante);
        }

        for (ProductoTallaEntity v : actuales) {
            if (!usadas.contains(v)) {
                v.setActivo(false);
            }
        }

        int total = 0;
        for (ProductoTallaEntity v : actuales) {
            if (Boolean.TRUE.equals(v.getActivo()) && v.getStockActual() != null) {
                total += v.getStockActual();
            }
        }
        producto.setStockActual(total);
    }

    private void registrarMovimiento(ProductoEntity producto, ProductoTallaEntity talla, TipoMovimiento tipo,
                                     Integer cantidad, Double costoUnitario, boolean esCompra, String motivo) {
        if (cantidad == null || cantidad <= 0) {
            return;
        }

        MovimientoInventarioEntity movimiento = new MovimientoInventarioEntity();
        movimiento.setProducto(producto);
        movimiento.setTalla(talla);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setCostoUnitario(costoUnitario);
        movimiento.setEsCompra(esCompra);
        movimiento.setMotivo(motivo);
        movimientoInventarioRepository.save(movimiento);
    }
}
