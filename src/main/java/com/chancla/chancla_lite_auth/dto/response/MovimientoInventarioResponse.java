package com.chancla.chancla_lite_auth.dto.response;

import java.time.LocalDateTime;

public class MovimientoInventarioResponse {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private Long tallaId;
    private String talla;
    private String tipo;
    private Integer cantidad;
    private String motivo;
    private Long referenciaId;
    private LocalDateTime createdAt;

    public MovimientoInventarioResponse() {
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public Long getTallaId() { return tallaId; }
    public void setTallaId(Long tallaId) { this.tallaId = tallaId; }

    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getReferenciaId() { return referenciaId; }
    public void setReferenciaId(Long referenciaId) { this.referenciaId = referenciaId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
