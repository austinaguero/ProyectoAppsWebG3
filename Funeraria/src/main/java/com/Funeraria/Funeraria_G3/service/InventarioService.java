package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.AlertaStock;
import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.MovimientoInventario;
import com.Funeraria.Funeraria_G3.domain.Producto;
import com.Funeraria.Funeraria_G3.domain.Usuario;
import com.Funeraria.Funeraria_G3.repository.AlertaStockRepository;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.MovimientoInventarioRepository;
import com.Funeraria.Funeraria_G3.repository.ProductoRepository;
import com.Funeraria.Funeraria_G3.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Movimientos del inventario: entradas (HU-14), salidas por servicios y ventas (HU-15 y HU-17)
// y las alertas de stock mínimo (HU-16). Todo cambio de stock pasa por aquí para que quede
// registrado en la bitácora.
@Service
@RequiredArgsConstructor
public class InventarioService {

    private static final String ACTIVO = "Activo";
    private static final String INACTIVO = "Inactivo";
    private static final String ENTRADA = "Entrada";
    private static final String SALIDA = "Salida";

    // Los repositorios son final para asegurar la inmutabilidad
    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstadoRepository estadoRepository;
    private final AlertaStockRepository alertaStockRepository;

    // Historial completo, del movimiento más reciente al más viejo
    @Transactional(readOnly = true)
    public List<MovimientoInventario> getMovimientos() {
        return movimientoInventarioRepository.findAllByOrderByFechaMovimientoDescIdMovimientoDesc();
    }

    // HU-16: alertas activas (productos que siguen por debajo de su stock mínimo)
    @Transactional(readOnly = true)
    public List<AlertaStock> getAlertasActivas() {
        return alertaStockRepository.findByEstadoNombreEstadoOrderByFechaAlertaDesc(ACTIVO);
    }

    // HU-16: historial de alertas (activas y desactivadas)
    @Transactional(readOnly = true)
    public List<AlertaStock> getAlertas() {
        return alertaStockRepository.findAllByOrderByFechaAlertaDescIdAlertaDesc();
    }

    // HU-14: registra la entrada de un producto al almacén (el controlador ya validó que la cantidad
    // sea mayor a cero): aumenta el stock disponible y guarda el movimiento con fecha, hora y responsable
    @Transactional
    public void registrarEntrada(MovimientoInventario movimiento) {
        var producto = productoRepository.findById(movimiento.getProducto().getIdProducto())
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe en el catálogo."));
        var usuario = usuarioRepository.findById(movimiento.getUsuario().getCedulaUsuario())
                .orElseThrow(() -> new IllegalArgumentException("El usuario responsable no existe."));
        if (producto.getEstado() == null || !ACTIVO.equals(producto.getEstado().getNombreEstado())) {
            throw new IllegalStateException("El producto no está activo.");
        }

        producto.setStockActual(producto.getStockActual() + movimiento.getCantidad());
        productoRepository.save(producto);

        movimiento.setProducto(producto);
        movimiento.setUsuario(usuario);
        movimiento.setTipoMovimiento(ENTRADA);
        movimiento.setDocumentoSoporte(movimiento.getDocumentoSoporte().trim());
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimiento.setEstado(getEstado(ACTIVO));
        movimientoInventarioRepository.save(movimiento);

        // HU-16 criterio 2: si la entrada repone el mínimo se desactiva la alerta
        actualizarAlerta(producto, false);
    }

    // HU-15: registra la salida de un producto (descuento por un servicio funerario): disminuye el stock
    // disponible y guarda el movimiento con fecha, hora y responsable. Quien llama ya validó las existencias.
    @Transactional
    public void registrarSalida(Producto producto, int cantidad, String documentoSoporte, Usuario usuario) {
        producto.setStockActual(producto.getStockActual() - cantidad);
        productoRepository.save(producto);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(producto);
        movimiento.setTipoMovimiento(SALIDA);
        movimiento.setCantidad(cantidad);
        movimiento.setDocumentoSoporte(documentoSoporte);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimiento.setUsuario(usuario);
        movimiento.setEstado(getEstado(ACTIVO));
        movimientoInventarioRepository.save(movimiento);

        // HU-16 criterio 1: si la salida deja el producto por debajo del mínimo se genera la alerta
        actualizarAlerta(producto, true);
    }

    // HU-18: devuelve un producto al almacén (anulación de una factura): aumenta el stock y guarda la entrada
    // con su documento y responsable; si repone el mínimo se desactiva la alerta (HU-16 criterio 2)
    @Transactional
    public void registrarDevolucion(Producto producto, int cantidad, String documentoSoporte, Usuario usuario) {
        producto.setStockActual(producto.getStockActual() + cantidad);
        productoRepository.save(producto);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(producto);
        movimiento.setTipoMovimiento(ENTRADA);
        movimiento.setCantidad(cantidad);
        movimiento.setDocumentoSoporte(documentoSoporte);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimiento.setUsuario(usuario);
        movimiento.setEstado(getEstado(ACTIVO));
        movimientoInventarioRepository.save(movimiento);

        actualizarAlerta(producto, false);
    }

    // HU-16: mantiene la alerta de stock mínimo del producto. Si las existencias quedan por debajo del mínimo
    // y «puedeCrear» (una salida, o un cambio del mínimo) se activa una alerta, si no había una activa.
    // Si las existencias quedan iguales o superiores al mínimo, la alerta activa pasa a «Inactivo» con la
    // fecha de desactivación; el registro se conserva como historial.
    @Transactional
    public void actualizarAlerta(Producto producto, boolean puedeCrear) {
        var activa = alertaStockRepository
                .findFirstByProductoIdProductoAndEstadoNombreEstado(producto.getIdProducto(), ACTIVO)
                .orElse(null);
        if (producto.getStockActual() < producto.getStockMinimo()) {
            if (activa == null && puedeCrear) {
                AlertaStock alerta = new AlertaStock();
                alerta.setProducto(producto);
                alerta.setStockAlerta(producto.getStockActual());
                alerta.setStockMinimo(producto.getStockMinimo());
                alerta.setFechaAlerta(LocalDateTime.now());
                alerta.setEstado(getEstado(ACTIVO));
                alertaStockRepository.save(alerta);
            }
        } else if (activa != null) {
            activa.setFechaDesactivacion(LocalDateTime.now());
            activa.setEstado(getEstado(INACTIVO));
            alertaStockRepository.save(activa);
        }
    }

    // Igual que en los otros servicios: el estado se busca por nombre
    private Estado getEstado(String nombre) {
        return estadoRepository.findByNombreEstado(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el estado " + nombre + "."));
    }
}
