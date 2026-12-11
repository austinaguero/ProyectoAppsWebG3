package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.DetalleVenta;
import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.Factura;
import com.Funeraria.Funeraria_G3.domain.Item;
import com.Funeraria.Funeraria_G3.domain.Venta;
import com.Funeraria.Funeraria_G3.repository.ClienteRepository;
import com.Funeraria.Funeraria_G3.repository.DetalleVentaRepository;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.FacturaRepository;
import com.Funeraria.Funeraria_G3.repository.ProductoRepository;
import com.Funeraria.Funeraria_G3.repository.UsuarioRepository;
import com.Funeraria.Funeraria_G3.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Ventas de productos (HU-17) y anulación de facturas (HU-18). Una venta descuenta
// inventario, así que siempre se registra dentro de una transacción.
@Service
@RequiredArgsConstructor
public class VentaService {

    private static final String ACTIVO = "Activo";

    // Los repositorios son final para asegurar la inmutabilidad
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final FacturaRepository facturaRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final EstadoRepository estadoRepository;
    private final InventarioService inventarioService;

    // Historial de ventas, la más reciente primero
    @Transactional(readOnly = true)
    public List<Venta> getVentas() {
        return ventaRepository.findAllByOrderByIdVentaDesc();
    }

    // HU-17: consulta SQL por número de venta, cédula o nombre del cliente (historial del cliente)
    @Transactional(readOnly = true)
    public List<Venta> consultaSQL(String texto) {
        return ventaRepository.consultaSQL(texto.trim());
    }

    // HU-17 criterio 2: productos del carrito cuya cantidad supera las existencias actuales
    // (el producto de cada línea devuelta trae el stock actual de la base)
    @Transactional(readOnly = true)
    public List<Item> getFaltantes(List<Item> carrito) {
        List<Item> faltantes = new ArrayList<>();
        for (Item item : carrito) {
            var producto = productoRepository.findById(item.getProducto().getIdProducto()).orElse(null);
            if (producto == null || item.getCantidad() > producto.getStockActual()) {
                if (producto != null) {
                    item.setProducto(producto);
                }
                faltantes.add(item);
            }
        }
        return faltantes;
    }

    // HU-17 criterio 1: registra la venta con su detalle (producto, cantidad, precio unitario y subtotal),
    // calcula el total, descuenta las existencias del inventario (salida con su movimiento, HU-16 incluida)
    // y la asocia al cliente. Como procesarCompra en Tienda, genera la factura y la devuelve.
    // El controlador ya validó el carrito, el cliente, el vendedor y el stock.
    @Transactional
    public Factura registrarVenta(List<Item> carrito, String cedulaCliente, String cedulaUsuario) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío.");
        }
        var cliente = clienteRepository.findById(cedulaCliente)
                .orElseThrow(() -> new IllegalArgumentException("El cliente no está registrado."));
        if (!ACTIVO.equals(cliente.getEstado().getNombreEstado())) {
            throw new IllegalArgumentException("El cliente no está activo.");
        }
        var usuario = usuarioRepository.findById(cedulaUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El vendedor no existe."));
        if (!getFaltantes(carrito).isEmpty()) {
            throw new IllegalStateException("No hay existencias suficientes.");
        }

        Estado activo = getEstado(ACTIVO);
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : carrito) {
            total = total.add(item.getSubtotal());
        }
        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setUsuario(usuario);
        venta.setFechaVenta(LocalDate.now());
        venta.setTotalVenta(total);
        venta.setEstado(activo);
        ventaRepository.saveAndFlush(venta); // Para tener el número de venta

        for (Item item : carrito) {
            var producto = productoRepository.findById(item.getProducto().getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            detalle.setSubtotal(item.getSubtotal());
            detalle.setEstado(activo);
            detalleVentaRepository.save(detalle);

            // Salida del inventario con su movimiento; si deja el producto bajo el mínimo genera la alerta (HU-16)
            inventarioService.registrarSalida(producto, item.getCantidad(), "Venta N.º " + venta.getIdVenta(), usuario);
        }

        // Factura de la venta con el siguiente número consecutivo (lo genera la base)
        Factura factura = new Factura();
        factura.setVenta(venta);
        factura.setCliente(cliente);
        factura.setFechaEmision(LocalDate.now());
        factura.setMontoTotal(total);
        factura.setEstado(activo);
        facturaRepository.save(factura);
        return factura;
    }

    // Estado de la venta o la factura por nombre
    private Estado getEstado(String nombre) {
        return estadoRepository.findByNombreEstado(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el estado " + nombre + "."));
    }
}
