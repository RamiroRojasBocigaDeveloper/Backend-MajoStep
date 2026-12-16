package com.chancla.chancla_lite_auth.service;

import com.chancla.chancla_lite_auth.dto.request.EditarPagoNominaRequest;
import com.chancla.chancla_lite_auth.dto.request.LiquidacionNominaRequest;
import com.chancla.chancla_lite_auth.dto.response.SueldoPagadoResponse;

import java.util.List;

public interface SueldoPagadoService {

    List<SueldoPagadoResponse> obtenerTodos();

    List<SueldoPagadoResponse> obtenerPorUsuario(Long usuarioId);

    SueldoPagadoResponse obtenerPorId(Long id);

    SueldoPagadoResponse liquidar(LiquidacionNominaRequest request);

    SueldoPagadoResponse actualizarPago(Long id, EditarPagoNominaRequest request);

    void eliminarPago(Long id);
}
