package com.chancla.chancla_lite_auth.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class LiquidacionNominaRequest {

    @NotNull(message = "El usuario (empleado) es obligatorio")
    private Long usuarioId;

    private LocalDate fechaPago;

    @Size(max = 255, message = "La observacion no puede exceder 255 caracteres")
    private String observacion;

    @NotEmpty(message = "Debe seleccionar al menos un dia trabajado")
    private List<Long> turnoIds;

    public LiquidacionNominaRequest() {
    }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public List<Long> getTurnoIds() { return turnoIds; }
    public void setTurnoIds(List<Long> turnoIds) { this.turnoIds = turnoIds; }
}
