package com.chancla.chancla_lite_auth;

import com.chancla.chancla_lite_auth.dto.request.EditarPagoNominaRequest;
import com.chancla.chancla_lite_auth.dto.request.LiquidacionNominaRequest;
import com.chancla.chancla_lite_auth.dto.response.SueldoPagadoResponse;
import com.chancla.chancla_lite_auth.entity.RolEntity;
import com.chancla.chancla_lite_auth.entity.SueldoPagadoEntity;
import com.chancla.chancla_lite_auth.entity.TurnoTrabajadoEntity;
import com.chancla.chancla_lite_auth.entity.UsuarioEntity;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;
import com.chancla.chancla_lite_auth.mapper.SueldoPagadoMapper;
import com.chancla.chancla_lite_auth.mapper.TurnoTrabajadoMapper;
import com.chancla.chancla_lite_auth.repository.SueldoPagadoRepository;
import com.chancla.chancla_lite_auth.repository.TurnoTrabajadoRepository;
import com.chancla.chancla_lite_auth.repository.UsuarioRepository;
import com.chancla.chancla_lite_auth.service.impl.SueldoPagadoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SueldoPagadoServiceImplTest {

    @Mock
    private SueldoPagadoRepository sueldoPagadoRepository;
    @Mock
    private TurnoTrabajadoRepository turnoTrabajadoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private SueldoPagadoMapper sueldoPagadoMapper;
    @Mock
    private TurnoTrabajadoMapper turnoTrabajadoMapper;

    @InjectMocks
    private SueldoPagadoServiceImpl sueldoPagadoService;

    private UsuarioEntity usuarioVendedor() {
        RolEntity rol = new RolEntity();
        rol.setNombre("vendedor");
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setNombre("Vendedor Test");
        usuario.setRol(rol);
        return usuario;
    }

    private TurnoTrabajadoEntity turno(Long id, UsuarioEntity usuario, double monto) {
        TurnoTrabajadoEntity t = new TurnoTrabajadoEntity();
        t.setId(id);
        t.setUsuario(usuario);
        t.setFecha(LocalDate.of(2026, 12, 12));
        t.setMonto(monto);
        t.setEstado(EstadoTurno.PENDIENTE);
        return t;
    }

    @Test
    void liquidaVariosTurnosPendientesYLosMarcaPagados() {
        UsuarioEntity usuario = usuarioVendedor();
        TurnoTrabajadoEntity t1 = turno(10L, usuario, 35000.0);
        TurnoTrabajadoEntity t2 = turno(11L, usuario, 35000.0);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(turnoTrabajadoRepository.findAllById(any())).thenReturn(List.of(t1, t2));
        when(sueldoPagadoRepository.save(any(SueldoPagadoEntity.class))).thenAnswer(inv -> {
            SueldoPagadoEntity p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });
        when(sueldoPagadoMapper.toResponse(any(SueldoPagadoEntity.class))).thenAnswer(inv -> {
            SueldoPagadoEntity p = inv.getArgument(0);
            SueldoPagadoResponse r = new SueldoPagadoResponse();
            r.setMonto(p.getMonto());
            r.setFechaPago(p.getFechaPago());
            return r;
        });
        when(turnoTrabajadoMapper.toResponseList(anyList())).thenReturn(List.of());

        LiquidacionNominaRequest req = new LiquidacionNominaRequest();
        req.setUsuarioId(1L);
        req.setFechaPago(LocalDate.of(2026, 12, 15));
        req.setTurnoIds(List.of(10L, 11L));

        SueldoPagadoResponse respuesta = sueldoPagadoService.liquidar(req);

        assertEquals(70000.0, respuesta.getMonto());
        assertEquals(EstadoTurno.PAGADO, t1.getEstado());
        assertEquals(EstadoTurno.PAGADO, t2.getEstado());
        verify(turnoTrabajadoRepository).saveAll(anyList());
    }

    @Test
    void rechazaTurnosYaPagados() {
        UsuarioEntity usuario = usuarioVendedor();
        TurnoTrabajadoEntity t1 = turno(10L, usuario, 35000.0);
        t1.setEstado(EstadoTurno.PAGADO);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(turnoTrabajadoRepository.findAllById(any())).thenReturn(List.of(t1));

        LiquidacionNominaRequest req = new LiquidacionNominaRequest();
        req.setUsuarioId(1L);
        req.setTurnoIds(List.of(10L));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> sueldoPagadoService.liquidar(req));
        assertTrue(ex.getMessage().contains("ya fue pagado"));
        verify(sueldoPagadoRepository, never()).save(any());
    }

    @Test
    void rechazaTurnosDeOtroUsuario() {
        UsuarioEntity usuario = usuarioVendedor();
        UsuarioEntity otro = usuarioVendedor();
        otro.setId(2L);
        TurnoTrabajadoEntity t1 = turno(10L, otro, 35000.0);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(turnoTrabajadoRepository.findAllById(any())).thenReturn(List.of(t1));

        LiquidacionNominaRequest req = new LiquidacionNominaRequest();
        req.setUsuarioId(1L);
        req.setTurnoIds(List.of(10L));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> sueldoPagadoService.liquidar(req));
        assertTrue(ex.getMessage().contains("mismo usuario"));
        verify(sueldoPagadoRepository, never()).save(any());
    }

    @Test
    void actualizaFechaYObservacionDelPago() {
        SueldoPagadoEntity pago = new SueldoPagadoEntity();
        pago.setId(5L);
        pago.setMonto(70000.0);
        pago.setFechaPago(LocalDate.of(2026, 12, 15));

        when(sueldoPagadoRepository.findById(5L)).thenReturn(Optional.of(pago));
        when(sueldoPagadoRepository.save(any(SueldoPagadoEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(turnoTrabajadoRepository.findBySueldoPagadoId(5L)).thenReturn(List.of());
        when(sueldoPagadoMapper.toResponse(any(SueldoPagadoEntity.class))).thenAnswer(inv -> {
            SueldoPagadoEntity p = inv.getArgument(0);
            SueldoPagadoResponse r = new SueldoPagadoResponse();
            r.setMonto(p.getMonto());
            r.setFechaPago(p.getFechaPago());
            r.setObservacion(p.getObservacion());
            return r;
        });
        when(turnoTrabajadoMapper.toResponseList(anyList())).thenReturn(List.of());

        EditarPagoNominaRequest req = new EditarPagoNominaRequest();
        req.setFechaPago(LocalDate.of(2026, 12, 16));
        req.setObservacion("Corregido");

        SueldoPagadoResponse respuesta = sueldoPagadoService.actualizarPago(5L, req);

        assertEquals(LocalDate.of(2026, 12, 16), respuesta.getFechaPago());
        assertEquals("Corregido", respuesta.getObservacion());
        assertEquals(70000.0, respuesta.getMonto());
        verify(sueldoPagadoRepository).save(pago);
    }
}
