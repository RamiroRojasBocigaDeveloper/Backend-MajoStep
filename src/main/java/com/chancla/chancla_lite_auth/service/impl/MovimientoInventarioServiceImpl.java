package com.chancla.chancla_lite_auth.service.impl;

import com.chancla.chancla_lite_auth.dto.request.MovimientoInventarioRequest;
import com.chancla.chancla_lite_auth.dto.response.MovimientoInventarioResponse;
import com.chancla.chancla_lite_auth.entity.MovimientoInventarioEntity;
import com.chancla.chancla_lite_auth.entity.ProductoEntity;
import com.chancla.chancla_lite_auth.entity.ProductoTallaEntity;
import com.chancla.chancla_lite_auth.enums.TipoMovimiento;
import com.chancla.chancla_lite_auth.mapper.MovimientoInventarioMapper;
import com.chancla.chancla_lite_auth.repository.MovimientoInventarioRepository;
import com.chancla.chancla_lite_auth.repository.ProductoRepository;
import com.chancla.chancla_lite_auth.repository.ProductoTallaRepository;
import com.chancla.chancla_lite_auth.service.ConfiguracionInventarioService;
import com.chancla.chancla_lite_auth.service.MovimientoInventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MovimientoInventarioServiceImpl implements MovimientoInventarioService {

    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final ProductoRepository productoRepository;
    private final ProductoTallaRepository productoTallaRepository;
    private final MovimientoInventarioMapper movimientoInventarioMapper;
    private final ConfiguracionInventarioService configuracionInventarioService;

    @Autowired
    public MovimientoInventarioServiceImpl(MovimientoInventarioRepository movimientoInventarioRepository,
                                           ProductoRepository productoRepository,
                                           ProductoTallaRepository productoTallaRepository,
                                           MovimientoInventarioMapper movimientoInventarioMapper,
                                           ConfiguracionInventarioService configuracionInventarioService) {
        this.movimientoInventarioRepository = movimientoInventarioRepository;
        this.productoRepository = productoRepository;
        this.productoTallaRepository = productoTallaRepository;
        this.movimientoInventarioMapper = movimientoInventarioMapper;
        this.configuracionInventarioService = configuracionInventarioService;
    }

    @Override
    public MovimientoInventarioResponse registrarMovimiento(MovimientoInventarioRequest request) {
        ProductoEntity producto = productoRepository.findByIdForUpdate(request.getProductoId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado ID: " + request.getProductoId()));

        TipoMovimiento tipo = TipoMovimiento.valueOf(request.getTipo().toUpperCase());

        // Con la carga inicial cerrada, la mercancía solo puede ingresar por el
        // módulo Compras (que registra el movimiento con esCompra = true). Las
        // entradas manuales de inventario dejarían de contar como inversión
        // inicial y descuadrarían la inversión, por eso se bloquean.
        if (tipo == TipoMovimiento.ENTRADA && configuracionInventarioService.isCargaInicialCerrada()) {
            throw new RuntimeException("La carga inicial de inventario ya está cerrada. Registra la entrada de mercancía mediante el módulo Compras.");
        }

        // Una entrada de inventario representa una compra: el costo unitario es obligatorio
        // para poder sumarla a la inversión en mercancía.
        if (tipo == TipoMovimiento.ENTRADA && request.getNuevoPrecioCompra() == null) {
            throw new RuntimeException("El costo unitario es obligatorio para registrar una entrada de inventario.");
        }

        ProductoTallaEntity variante = null;
        if (request.getTallaId() != null) {
            variante = productoTallaRepository.findByIdForUpdate(request.getTallaId())
                    .orElseThrow(() -> new RuntimeException("Talla no encontrada ID: " + request.getTallaId()));
            if (!variante.getProducto().getId().equals(producto.getId())) {
                throw new RuntimeException("La talla seleccionada no pertenece al producto.");
            }
        }

        // Validación previa para asegurar que la acción es posible antes de que el trigger la ejecte
        if (tipo == TipoMovimiento.SALIDA || tipo == TipoMovimiento.AJUSTE) {
        	// Aquí AJUSTE se maneja como correción. Para mantener la misma lógica de antes (salida):
            int disponible = variante != null ? variante.getStockActual() : producto.getStockActual();
            if (tipo == TipoMovimiento.SALIDA && disponible < request.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para realizar salida manual.");
            }
        }

        // Actualizar precio de producto si se provee
        if (tipo == TipoMovimiento.ENTRADA) {
            boolean actualizoPrecio = false;
            if (request.getNuevoPrecioCompra() != null) {
                producto.setPrecioCompra(request.getNuevoPrecioCompra());
                actualizoPrecio = true;
            }
            if (request.getNuevoPrecioVenta() != null) {
                producto.setPrecioVenta(request.getNuevoPrecioVenta());
                actualizoPrecio = true;
            }
            if (actualizoPrecio) {
                productoRepository.save(producto);
            }
        }

        // Actualizar el stock manualmente (Reemplazo del trigger trg_mov_inv_ai).
        // Si se indica una talla, se ajusta la variante; el total del producto se
        // mantiene sincronizado como la suma de sus tallas.
        int delta = tipo == TipoMovimiento.ENTRADA ? request.getCantidad() : -request.getCantidad();
        if (variante != null) {
            variante.setStockActual(variante.getStockActual() + delta);
            productoTallaRepository.save(variante);
        }
        producto.setStockActual(producto.getStockActual() + delta);
        // Guardamos el producto con su nuevo stock y/o precio
        productoRepository.save(producto);

        // Crear Movimiento
        MovimientoInventarioEntity movimento = movimientoInventarioMapper.toEntity(request);
        movimento.setProducto(producto);
        movimento.setTalla(variante);
        movimento.setTipo(tipo);

        // Las entradas manuales de inventario NO vienen del módulo Compras: se
        // marcan con esCompra = false para que cuenten una sola vez como
        // "entrada sin compra" en la inversión (y no se dupliquen con las
        // compras registradas). Los reversos de edición de venta también quedan
        // con esCompra = false pero con referenciaId, por lo que se excluyen.
        if (tipo == TipoMovimiento.ENTRADA) {
            movimento.setCostoUnitario(request.getNuevoPrecioCompra());
            movimento.setEsCompra(Boolean.FALSE);
        }

        MovimientoInventarioEntity guardado = movimientoInventarioRepository.save(movimento);
        return movimientoInventarioMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponse> obtenerHistorialPorProducto(Long productoId) {
        return movimientoInventarioMapper.toResponseList(movimientoInventarioRepository.findByProductoId(productoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponse> obtenerTodoElHistorial() {
        return movimientoInventarioMapper.toResponseList(movimientoInventarioRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoInventarioResponse obtenerPorId(Long id) {
        MovimientoInventarioEntity movimiento = movimientoInventarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movimiento de inventario no encontrado."));
        return movimientoInventarioMapper.toResponse(movimiento);
    }
}
