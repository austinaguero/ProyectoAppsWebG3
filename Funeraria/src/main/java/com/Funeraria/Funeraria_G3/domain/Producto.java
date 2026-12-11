package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

// Producto o insumo del catálogo de inventario (mantenimiento de productos y HU-14)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_productos_tb")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre no puede estar vacío.")
    @Size(max = 100, message = "El nombre no puede tener más de 100 caracteres.")
    private String nombreProducto;

    @Column(nullable = false, length = 500)
    @NotBlank(message = "La descripción no puede estar vacía.")
    @Size(max = 500, message = "La descripción no puede tener más de 500 caracteres.")
    private String descripcion;

    @Column(precision = 10, scale = 2)
    @NotNull(message = "El precio no puede estar vacío.")
    @DecimalMin(value = "0.01", inclusive = true, message = "El precio debe ser mayor a 0.")
    private BigDecimal precioUnitario;

    // Existencias disponibles en el almacén: un producto nuevo inicia en 0 y solo cambian
    // con los movimientos de inventario (HU-14), no desde el formulario del producto
    @Column(nullable = false)
    private Integer stockActual;

    // Existencias mínimas (HU-16)
    @Column(nullable = false)
    @NotNull(message = "El stock mínimo no puede estar vacío.")
    @Min(value = 0, message = "El stock mínimo debe ser un número mayor o igual a 0.")
    private Integer stockMinimo;

    // Foto del producto en Firebase Storage (URL firmada, como rutaImagen en Tienda)
    @Column(length = 1024)
    private String rutaImagen;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
