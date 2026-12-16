package com.chancla.chancla_lite_auth.service.impl;

import com.chancla.chancla_lite_auth.dto.request.EditarPagoNominaRequest;
import com.chancla.chancla_lite_auth.dto.request.LiquidacionNominaRequest;
import com.chancla.chancla_lite_auth.dto.response.SueldoPagadoResponse;
import com.chancla.chancla_lite_auth.dto.response.TurnoTrabajadoResponse;
import com.chancla.chancla_lite_auth.entity.SueldoPagadoEntity;
import com.chancla.chancla_lite_auth.entity.TurnoTrabajadoEntity;
import com.chancla.chancla_lite_auth.entity.UsuarioEntity;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;
import com.chancla.chancla_lite_auth.mapper.SueldoPagadoMapper;
import com.chancla.chancla_lite_auth.mapper.TurnoTrabajadoMapper;
import com.chancla.chancla_lite_auth.repository.SueldoPagadoRepository;
import com.chancla.chancla_lite_auth.repository.TurnoTrabajadoRepository;
import com.chancla.chancla_lite_auth.repository.UsuarioRepository;
import com.chancla.chancla_lite_auth.service.SueldoPagadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class SueldoPagadoServiceImpl implements SueldoPagadoService {

    private final SueldoPagadoRepository sueldoPagadoRepository;
    private final TurnoTrabajadoRepository turnoTrabajadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SueldoPagadoMapper sueldoPagadoMapper;
    private final TurnoTrabajadoMapper turnoTrabajadoMapper;

    @Autowired
    public SueldoPagadoServiceImpl(SueldoPagadoRepository sueldoPagadoRepository,
                                   TurnoTrabajadoRepository turnoTrabajadoRepository,
                                   UsuarioRepository usuarioRepository,
                                   SueldoPagadoMapper sueldoPagadoMapper,
                                   TurnoTrabajadoMapper turnoTrabajadoMapper) {
        this.sueldoPagadoRepository = sueldoPagadoRepository;
        this.turnoTrabajadoRepository = turnoTrabajadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.sueldoPagadoMapper = sueldoPagadoMapper;
        this.turnoTrabajadoMapper = turnoTrabajadoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SueldoPagadoResponse> obtenerTodos() {
        return sueldoPagadoRepository.findAll().stream()
                .map(this::toResponseConTurnos)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SueldoPagadoResponse> obtenerPorUsuario(Long usuarioId) {
        return sueldoPagadoRepository.findByUsuarioId(usuarioId).stream()
                .map(this::toResponseConTurnos)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SueldoPagadoResponse obtenerPorId(Long id) {
        SueldoPagadoEntity pago = sueldoPagadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro de pago no encontrado."));
        return toResponseConTurnos(pago);
    }

    @Override
    public SueldoPagadoResponse liquidar(LiquidacionNominaRequest request) {
        UsuarioEntity usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        List<Long> ids = request.getTurnoIds();
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("Debe seleccionar al menos un dia trabajado.");
        }

        Set<Long> idsUnicos = new HashSet<>(ids);
        List<TurnoTrabajadoEntity> turnos = turnoTrabajadoRepository.findAllById(idsUnicos);
        if (turnos.size() != idsUnicos.size()) {
            throw new RuntimeException("Uno o mas turnos no existen.");
        }

        double total = 0.0;
        for (TurnoTrabajadoEntity turno : turnos) {
            if (turno.getUsuario() == null || !turno.getUsuario().getId().equals(usuario.getId())) {
                throw new RuntimeException("Todos los turnos seleccionados deben pertenecer al mismo usuario.");
            }
            if (turno.getEstado() != EstadoTurno.PENDIENTE) {
                throw new RuntimeException("El turno del " + turno.getFecha() + " ya fue pagado.");
            }
            total += turno.getMonto() != null ? turno.getMonto() : 0.0;
        }

        LocalDate fechaPago = request.getFechaPago() != null ? request.getFechaPago() : LocalDate.now();

        SueldoPagadoEntity pago = new SueldoPagadoEntity();
        pago.setUsuario(usuario);
        pago.setMonto(total);
        pago.setFechaPago(fechaPago);
        pago.setObservacion(request.getObservacion());
        pago.setCreatedBy(usuarioActual());
        pago = sueldoPagadoRepository.save(pago);

        for (TurnoTrabajadoEntity turno : turnos) {
            turno.setEstado(EstadoTurno.PAGADO);
            turno.setSueldoPagado(pago);
        }
        turnoTrabajadoRepository.saveAll(turnos);

        return toResponseConTurnos(pago, turnos);
    }

    @Override
    public SueldoPagadoResponse actualizarPago(Long id, EditarPagoNominaRequest request) {
        SueldoPagadoEntity pago = sueldoPagadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro de pago no encontrado."));

        pago.setFechaPago(request.getFechaPago());
        pago.setObservacion(request.getObservacion());

        return toResponseConTurnos(sueldoPagadoRepository.save(pago));
    }

    @Override
    public void eliminarPago(Long id) {
        SueldoPagadoEntity pago = sueldoPagadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro de pago no encontrado."));

        List<TurnoTrabajadoEntity> turnos = turnoTrabajadoRepository.findBySueldoPagadoId(id);
        for (TurnoTrabajadoEntity turno : turnos) {
            turno.setEstado(EstadoTurno.PENDIENTE);
            turno.setSueldoPagado(null);
        }
        turnoTrabajadoRepository.saveAll(turnos);

        sueldoPagadoRepository.delete(pago);
    }

    private SueldoPagadoResponse toResponseConTurnos(SueldoPagadoEntity pago) {
        List<TurnoTrabajadoEntity> turnos = turnoTrabajadoRepository.findBySueldoPagadoId(pago.getId());
        return toResponseConTurnos(pago, turnos);
    }

    private SueldoPagadoResponse toResponseConTurnos(SueldoPagadoEntity pago, List<TurnoTrabajadoEntity> turnos) {
        SueldoPagadoResponse response = sueldoPagadoMapper.toResponse(pago);
        List<TurnoTrabajadoResponse> turnosResponse = turnoTrabajadoMapper.toResponseList(turnos);
        response.setTurnos(turnosResponse);
        return response;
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
