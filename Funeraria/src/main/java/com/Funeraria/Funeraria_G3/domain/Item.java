package com.Funeraria.Funeraria_G3.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

// HU-17: producto del carrito de la venta, igual que Item en Tienda. No es una tabla:
// el carrito vive en la sesión hasta que se confirma la venta.
@Getter
@Setter
@NoArgsConstructor
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;

    // Producto ya cargado de la base
    private Producto producto;

    // Cantidad que lleva el cliente
    private int cantidad;

    // Precio del producto al agregarlo al carrito
    private BigDecimal precioUnitario;

    // Subtotal de la línea
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
