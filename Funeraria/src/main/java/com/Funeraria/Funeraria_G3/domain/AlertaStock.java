package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.*;

// HU-16: alerta de stock mínimo de un producto. Está «Activo» mientras el producto siga por debajo del
// mínimo y pasa a «Inactivo» cuando una entrada lo repone; el registro se conserva como historial.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_alertas_stock_tb")
public class AlertaStock implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Integer idAlerta;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    // Existencias que dejó la salida que generó la alerta
    @Column(nullable = false)
    private Integer stockAlerta;

    // Stock mínimo configurado cuando se generó la alerta
    @Column(nullable = false)
    private Integer stockMinimo;

    @Column(nullable = false)
    private LocalDateTime fechaAlerta;

    // Cuando una entrada dejó las existencias iguales o superiores al mínimo
    private LocalDateTime fechaDesactivacion;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
