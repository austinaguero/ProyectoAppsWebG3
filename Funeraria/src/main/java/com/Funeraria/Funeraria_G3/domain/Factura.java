package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

// Factura de una venta de productos (como la Factura del carrito de Tienda); su número es consecutivo
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_facturacion_tb")
public class Factura implements Serializable {

    private static final long serialVersionUID = 1L;

    // Número consecutivo de la factura (AUTO_INCREMENT, no se reutiliza)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_factura")
    private Integer idFactura;

    // Venta que documenta la factura (una sola factura por venta)
    @ManyToOne
    @JoinColumn(name = "id_venta")
    private Venta venta;

    @ManyToOne
    @JoinColumn(name = "cedula_cliente")
    private Cliente cliente;

    private LocalDate fechaEmision;

    @Column(precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
