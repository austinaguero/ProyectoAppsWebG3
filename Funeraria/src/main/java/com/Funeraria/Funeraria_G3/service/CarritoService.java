package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Item;
import com.Funeraria.Funeraria_G3.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-17: carrito de la venta de productos, igual que CarritoService en Tienda: vive en la sesión
// hasta que el encargado de ventas confirma la venta
@Service
@RequiredArgsConstructor
public class CarritoService {

    private static final String ATRIBUTO_CARRITO = "carritoVenta";

    // El repositorio es final para asegurar la inmutabilidad
    private final ProductoRepository productoRepository;

    // --- Gestión de la sesión ---
    public List<Item> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<Item> carrito = (List<Item>) session.getAttribute(ATRIBUTO_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    // El carrito vive en la sesión del vendedor; no se guarda en la base hasta que se registra la venta
    public void guardarCarrito(HttpSession session, List<Item> carrito) {
        session.setAttribute(ATRIBUTO_CARRITO, carrito);
    }

    // Después de facturar (o si el vendedor cancela) se borra el carrito de la sesión
    public void limpiarCarrito(HttpSession session) {
        session.removeAttribute(ATRIBUTO_CARRITO);
    }

    // El producto en el carrito o null si no está
    public Item buscarItem(List<Item> carrito, Integer idProducto) {
        for (Item item : carrito) {
            if (item.getProducto().getIdProducto().equals(idProducto)) {
                return item;
            }
        }
        return null;
    }

    // Agrega el producto al carrito; si ya estaba se suma la cantidad (como en Tienda).
    // El controlador ya validó que la cantidad total no supere las existencias.
    @Transactional(readOnly = true)
    public void agregarProducto(List<Item> carrito, Integer idProducto, int cantidad) {
        var producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        if (!"Activo".equals(producto.getEstado().getNombreEstado())) {
            throw new IllegalArgumentException("El producto no está activo.");
        }
        Item item = buscarItem(carrito, idProducto);
        if (item != null) {
            item.setCantidad(item.getCantidad() + cantidad);
            item.setProducto(producto);
        } else {
            item = new Item();
            item.setProducto(producto);
            item.setCantidad(cantidad);
            item.setPrecioUnitario(producto.getPrecioUnitario()); // Precio al momento de la venta
            carrito.add(item);
        }
    }

    // Quita la línea completa del producto, sin importar la cantidad que tuviera
    public void eliminarItem(List<Item> carrito, Integer idProducto) {
        Item item = buscarItem(carrito, idProducto);
        if (item != null) {
            carrito.remove(item);
        }
    }

    // Cambia la cantidad de un producto del carrito (como actualizarCantidad en Tienda). Con 0 o menos se quita
    // la línea. El controlador ya validó que la cantidad nueva no supere las existencias.
    public void actualizarCantidad(List<Item> carrito, Integer idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, idProducto);
            return;
        }
        Item item = buscarItem(carrito, idProducto);
        if (item != null) {
            item.setCantidad(nuevaCantidad);
        }
    }

    // Suma de los subtotales; se usa BigDecimal para no perder céntimos como pasa con double
    public BigDecimal calcularTotal(List<Item> carrito) {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : carrito) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
}
