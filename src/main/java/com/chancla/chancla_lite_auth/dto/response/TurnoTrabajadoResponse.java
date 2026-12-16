package com.chancla.chancla_lite_auth.dto.response;

import com.chancla.chancla_lite_auth.enums.EstadoTurno;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TurnoTrabajadoResponse {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private LocalDate fecha;
    private Double monto;
    private EstadoTurno estado;
    private String observacion;
    private Long sueldoPagadoId;
    private String createdByNombre;
    private LocalDateTime createdAt;

    public TurnoTrabajadoResponse() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    public EstadoTurno getEstado() { return estado; }
    public void setEstado(EstadoTurno estado) { this.estado = estado; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public Long getSueldoPagadoId() { return sueldoPagadoId; }
    public void setSueldoPagadoId(Long sueldoPagadoId) { this.sueldoPagadoId = sueldoPagadoId; }

    public String getCreatedByNombre() { return createdByNombre; }
    public void setCreatedByNombre(String createdByNombre) { this.createdByNombre = createdByNombre; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
