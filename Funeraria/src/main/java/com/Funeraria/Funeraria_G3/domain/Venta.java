package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.*;

// HU-17: venta de productos funerarios a un cliente (queda en su historial de compras)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_ventas_tb")
public class Venta implements Serializable {

    private static final long serialVersionUID = 1L;

    // Número de venta
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @ManyToOne
    @JoinColumn(name = "cedula_cliente")
    private Cliente cliente;

    // Vendedor (rol «Encargado de ventas») que registró la venta
    @ManyToOne
    @JoinColumn(name = "cedula_usuario")
    private Usuario usuario;

    private LocalDate fechaVenta;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalVenta;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    // Relación de uno a muchos con el detalle de la venta (producto, cantidad, precio y subtotal)
    // Sin "cascade" ni "orphanRemoval" para evitar la propagación de operaciones.
    @OneToMany(mappedBy = "venta")
    private List<DetalleVenta> detalles;

    // Factura de la venta (la base permite una sola por venta)
    // Sin "cascade" ni "orphanRemoval" para evitar la propagación de operaciones.
    @OneToMany(mappedBy = "venta")
    private List<Factura> facturas;
}
