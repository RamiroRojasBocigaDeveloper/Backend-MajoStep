package com.chancla.chancla_lite_auth.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class SueldoPagadoResponse {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private Double monto;
    private LocalDate fechaPago;
    private String observacion;
    private String createdByNombre;
    private LocalDateTime createdAt;
    private List<TurnoTrabajadoResponse> turnos;

    public SueldoPagadoResponse() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getCreatedByNombre() { return createdByNombre; }
    public void setCreatedByNombre(String createdByNombre) { this.createdByNombre = createdByNombre; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<TurnoTrabajadoResponse> getTurnos() { return turnos; }
    public void setTurnos(List<TurnoTrabajadoResponse> turnos) { this.turnos = turnos; }
}
