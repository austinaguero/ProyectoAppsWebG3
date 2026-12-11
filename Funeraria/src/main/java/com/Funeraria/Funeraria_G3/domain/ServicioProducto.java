package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

// HU-15: producto o insumo requerido por un servicio funerario (la orden de servicio)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_servicio_producto_tb")
public class ServicioProducto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio_producto")
    private Integer idServicioProducto;

    @ManyToOne
    @JoinColumn(name = "id_servicio")
    private Servicio servicio;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @NotNull(message = "La cantidad no puede estar vacía.")
    @Min(value = 1, message = "La cantidad debe ser mayor a cero.")
    private Integer cantidad;

    // Cantidad por el precio unitario del producto al agregarlo
    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
