package com.chancla.chancla_lite_auth.entity;

import com.chancla.chancla_lite_auth.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "movimientos_inventario")
@AllArgsConstructor
@NoArgsConstructor
public class MovimientoInventarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductoEntity producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_talla_id")
    private ProductoTallaEntity talla;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "costo_unitario")
    private Double costoUnitario;

    @Column(name = "es_compra", nullable = false)
    private Boolean esCompra = false;

    @Column(nullable = false, length = 100)
    private String motivo;

    @Column(name = "referencia_id")
    private Long referenciaId;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
