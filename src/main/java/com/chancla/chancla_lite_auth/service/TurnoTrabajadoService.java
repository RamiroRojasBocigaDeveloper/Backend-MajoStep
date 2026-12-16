package com.chancla.chancla_lite_auth.service;

import com.chancla.chancla_lite_auth.dto.request.TurnoTrabajadoRequest;
import com.chancla.chancla_lite_auth.dto.response.TurnoTrabajadoResponse;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;

import java.util.List;

public interface TurnoTrabajadoService {

    List<TurnoTrabajadoResponse> obtenerTodos();

    List<TurnoTrabajadoResponse> obtenerPendientes();

    List<TurnoTrabajadoResponse> obtenerPorUsuario(Long usuarioId, EstadoTurno estado);

    TurnoTrabajadoResponse registrar(TurnoTrabajadoRequest request);

    TurnoTrabajadoResponse actualizar(Long id, TurnoTrabajadoRequest request);

    void eliminar(Long id);
}
