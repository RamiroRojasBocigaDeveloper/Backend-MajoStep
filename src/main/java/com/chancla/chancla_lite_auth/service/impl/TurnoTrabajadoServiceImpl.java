package com.chancla.chancla_lite_auth.service.impl;

import com.chancla.chancla_lite_auth.dto.request.TurnoTrabajadoRequest;
import com.chancla.chancla_lite_auth.dto.response.TurnoTrabajadoResponse;
import com.chancla.chancla_lite_auth.entity.TurnoTrabajadoEntity;
import com.chancla.chancla_lite_auth.entity.UsuarioEntity;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;
import com.chancla.chancla_lite_auth.mapper.TurnoTrabajadoMapper;
import com.chancla.chancla_lite_auth.repository.TurnoTrabajadoRepository;
import com.chancla.chancla_lite_auth.repository.UsuarioRepository;
import com.chancla.chancla_lite_auth.service.TurnoTrabajadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TurnoTrabajadoServiceImpl implements TurnoTrabajadoService {

    private final TurnoTrabajadoRepository turnoTrabajadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TurnoTrabajadoMapper turnoTrabajadoMapper;

    @Autowired
    public TurnoTrabajadoServiceImpl(TurnoTrabajadoRepository turnoTrabajadoRepository,
                                     UsuarioRepository usuarioRepository,
                                     TurnoTrabajadoMapper turnoTrabajadoMapper) {
        this.turnoTrabajadoRepository = turnoTrabajadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.turnoTrabajadoMapper = turnoTrabajadoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoTrabajadoResponse> obtenerTodos() {
        return turnoTrabajadoMapper.toResponseList(
                turnoTrabajadoRepository.findAllByOrderByFechaDescCreatedAtDesc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoTrabajadoResponse> obtenerPendientes() {
        return turnoTrabajadoMapper.toResponseList(
                turnoTrabajadoRepository.findByEstadoOrderByFechaDesc(EstadoTurno.PENDIENTE));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoTrabajadoResponse> obtenerPorUsuario(Long usuarioId, EstadoTurno estado) {
        List<TurnoTrabajadoEntity> turnos = (estado != null)
                ? turnoTrabajadoRepository.findByEstadoAndUsuarioIdOrderByFechaDesc(estado, usuarioId)
                : turnoTrabajadoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
        return turnoTrabajadoMapper.toResponseList(turnos);
    }

    @Override
    public TurnoTrabajadoResponse registrar(TurnoTrabajadoRequest request) {
        UsuarioEntity usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        validarRol(usuario);

        Optional<TurnoTrabajadoEntity> existente =
                turnoTrabajadoRepository.findByUsuarioIdAndFecha(request.getUsuarioId(), request.getFecha());
        if (existente.isPresent()) {
            throw new RuntimeException("Ya existe un turno registrado para este usuario en esa fecha.");
        }

        TurnoTrabajadoEntity turno = new TurnoTrabajadoEntity();
        turno.setUsuario(usuario);
        turno.setFecha(request.getFecha());
        turno.setMonto(request.getMonto());
        turno.setObservacion(request.getObservacion());
        turno.setEstado(EstadoTurno.PENDIENTE);
        turno.setCreatedBy(usuarioActual());

        return turnoTrabajadoMapper.toResponse(turnoTrabajadoRepository.save(turno));
    }

    @Override
    public TurnoTrabajadoResponse actualizar(Long id, TurnoTrabajadoRequest request) {
        TurnoTrabajadoEntity turno = turnoTrabajadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado."));

        if (turno.getEstado() == EstadoTurno.PAGADO) {
            throw new RuntimeException("No se puede editar un turno que ya fue pagado.");
        }

        UsuarioEntity usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        validarRol(usuario);

        Optional<TurnoTrabajadoEntity> existente =
                turnoTrabajadoRepository.findByUsuarioIdAndFecha(request.getUsuarioId(), request.getFecha());
        if (existente.isPresent() && !existente.get().getId().equals(id)) {
            throw new RuntimeException("Ya existe un turno registrado para este usuario en esa fecha.");
        }

        turno.setUsuario(usuario);
        turno.setFecha(request.getFecha());
        turno.setMonto(request.getMonto());
        turno.setObservacion(request.getObservacion());

        return turnoTrabajadoMapper.toResponse(turnoTrabajadoRepository.save(turno));
    }

    @Override
    public void eliminar(Long id) {
        TurnoTrabajadoEntity turno = turnoTrabajadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado."));

        if (turno.getEstado() == EstadoTurno.PAGADO) {
            throw new RuntimeException("No se puede eliminar un turno que ya fue pagado.");
        }

        turnoTrabajadoRepository.delete(turno);
    }

    private void validarRol(UsuarioEntity usuario) {
        String rol = usuario.getRol() != null && usuario.getRol().getNombre() != null
                ? usuario.getRol().getNombre().toLowerCase()
                : "";
        if (!rol.equals("vendedor") && !rol.equals("administrador")) {
            throw new RuntimeException("Solo vendedores y administradores reciben sueldo.");
        }
    }

    private UsuarioEntity usuarioActual() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getName() != null) {
                return usuarioRepository.findByEmail(auth.getName()).orElse(null);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
