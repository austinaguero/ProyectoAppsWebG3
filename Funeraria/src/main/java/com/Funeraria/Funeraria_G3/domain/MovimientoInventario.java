package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.*;

// HU-14: movimiento del inventario (entrada al almacén; en la HU-15 también las salidas)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_movimientos_inventario_tb")
public class MovimientoInventario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Integer idMovimiento;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    // «Entrada» o «Salida»
    @Column(nullable = false, length = 20)
    private String tipoMovimiento;

    // Siempre positiva; el controlador valida que sea mayor a cero (HU-14 criterio 2)
    @Column(nullable = false)
    private Integer cantidad;

    // Factura, guía o documento que respalda el movimiento
    @Column(length = 100)
    @NotBlank
    @Size(max = 100)
    private String documentoSoporte;

    // Fecha y hora del movimiento
    @Column(nullable = false)
    private LocalDateTime fechaMovimiento;

    // Usuario responsable del movimiento
    @ManyToOne
    @JoinColumn(name = "cedula_usuario")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
