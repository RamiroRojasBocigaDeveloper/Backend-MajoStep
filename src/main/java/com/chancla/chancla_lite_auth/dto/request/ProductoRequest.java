package com.chancla.chancla_lite_auth.dto.request;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

public class ProductoRequest {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @NotBlank(message = "La referencia es obligatoria")
    @Size(max = 50, message = "La referencia no puede exceder 50 caracteres")
    private String referencia;

    @NotNull(message = "La categoría es obligatoria")
    private Integer categoriaId;

    @NotNull(message = "El precio de compra es obligatorio")
    @PositiveOrZero(message = "El precio de compra debe ser cero o positivo")
    private Double precioCompra;

    @NotNull(message = "El precio de venta es obligatorio")
    @PositiveOrZero(message = "El precio de venta debe ser cero o positivo")
    private Double precioVenta;

    @Min(value = 0, message = "El stock inicial no puede ser negativo")
    private Integer stockActual;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    private Boolean activo = true;

    private String imagenUrl;
    
    @Size(max = 50, message = "La talla no puede exceder 50 caracteres")
    private String talla;

    @Valid
    private List<TallaRequest> tallas = new ArrayList<>();

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    public static class TallaRequest {
        private Long id;

        @NotBlank(message = "La talla es obligatoria")
        @Size(max = 10, message = "La talla no puede exceder 10 caracteres")
        private String talla;

        @Min(value = 0, message = "El stock de la talla no puede ser negativo")
        private Integer stockActual = 0;

        @Min(value = 0, message = "El stock mínimo de la talla no puede ser negativo")
        private Integer stockMinimo = 0;

        private Boolean activo = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getTalla() { return talla; }
        public void setTalla(String talla) { this.talla = talla; }

        public Integer getStockActual() { return stockActual; }
        public void setStockActual(Integer stockActual) { this.stockActual = stockActual; }

        public Integer getStockMinimo() { return stockMinimo; }
        public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }

        public Boolean getActivo() { return activo; }
        public void setActivo(Boolean activo) { this.activo = activo; }
    }

    public ProductoRequest() {
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public Double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(Double precioCompra) { this.precioCompra = precioCompra; }

    public Double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(Double precioVenta) { this.precioVenta = precioVenta; }

    public Integer getStockActual() { return stockActual; }
    public void setStockActual(Integer stockActual) { this.stockActual = stockActual; }

    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }

    public List<TallaRequest> getTallas() { return tallas; }
    public void setTallas(List<TallaRequest> tallas) { this.tallas = tallas; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
