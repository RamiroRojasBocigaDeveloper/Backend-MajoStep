package com.chancla.chancla_lite_auth.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EditarPagoNominaRequest {

    @NotNull(message = "La fecha de pago es obligatoria")
    private LocalDate fechaPago;

    @Size(max = 255, message = "La observacion no puede exceder 255 caracteres")
    private String observacion;

    public EditarPagoNominaRequest() {
    }

    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
