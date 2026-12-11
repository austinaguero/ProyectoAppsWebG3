package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Item;
import com.Funeraria.Funeraria_G3.service.CarritoService;
import com.Funeraria.Funeraria_G3.service.ClienteService;
import com.Funeraria.Funeraria_G3.service.ConstanteService;
import com.Funeraria.Funeraria_G3.service.FacturaService;
import com.Funeraria.Funeraria_G3.service.ProductoService;
import com.Funeraria.Funeraria_G3.service.UsuarioService;
import com.Funeraria.Funeraria_G3.service.VentaService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU-17: venta de productos funerarios con un carrito en la sesión, igual que el carrito de Tienda
// (menú «Facturación», módulo de Ventas y Facturación)
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/venta")
public class VentaController {

    private final VentaService ventaService;
    private final CarritoService carritoService;
    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final FacturaService facturaService;
    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    // Historial de ventas
    @GetMapping("/listado")
    public String listado(Model model) {
        var ventas = ventaService.getVentas();
        model.addAttribute("ventas", ventas);
        model.addAttribute("totalVentas", ventas.size());
        return "venta/listado";
    }

    // HU-17: consulta SQL por número de venta, cédula o nombre del cliente (historial de compras del cliente)
    @PostMapping("/consultaSQL")
    public String consultaSQL(@RequestParam() String buscar, Model model) {
        var ventas = ventaService.consultaSQL(buscar);
        model.addAttribute("ventas", ventas);
        model.addAttribute("totalVentas", ventas.size());
        model.addAttribute("buscar", buscar);
        return "venta/listado";
    }

    // --- Carrito de la venta ---
    @GetMapping("/carrito")
    public String carrito(HttpSession session, Model model) {
        cargarCarrito(carritoService.obtenerCarrito(session), model);
        model.addAttribute("productosActivos", productoService.getProductos(true));
        return "venta/carrito";
    }

    // Datos del fragmento del carrito: productos, total y la confirmación (cliente; el vendedor es el usuario conectado)
    private void cargarCarrito(List<Item> carrito, Model model) {
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        model.addAttribute("clientes", clienteService.getClientes(true));
    }

    // Agrega un producto con su cantidad al carrito (si ya estaba, se suma). Igual que /carrito/agregar en
    // Tienda: se llama con AJAX (addCart en rutinas.js) y devuelve solo el fragmento del carrito
    @PostMapping("/carrito/agregar")
    public ModelAndView agregar(@RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer cantidad,
            HttpSession session, Model model) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        var producto = idProducto == null ? null : productoService.getProducto(idProducto).orElse(null);
        String error = null;
        if (producto == null || cantidad == null || cantidad <= 0) {
            // Falta el producto o la cantidad no es mayor a cero
            error = messageSource.getMessage("venta.error01", null, Locale.getDefault());
        } else {
            Item item = carritoService.buscarItem(carrito, idProducto);
            int total = cantidad + (item != null ? item.getCantidad() : 0);
            if (total > producto.getStockActual()) {
                // HU-17 criterio 2: la cantidad supera las existencias disponibles
                error = messageSource.getMessage("venta.error02",
                        new Object[]{producto.getNombreProducto(), producto.getStockActual()}, Locale.getDefault());
            } else {
                try {
                    carritoService.agregarProducto(carrito, idProducto, cantidad);
                    carritoService.guardarCarrito(session, carrito);
                    model.addAttribute("mensajeCarrito",
                            messageSource.getMessage("venta.productoAgregado", null, Locale.getDefault()));
                } catch (IllegalArgumentException e) {
                    // El producto no existe o no está activo
                    error = messageSource.getMessage("venta.error05", null, Locale.getDefault());
                }
            }
        }
        model.addAttribute("errorMensaje", error);
        cargarCarrito(carrito, model);
        return new ModelAndView("venta/fragmentos :: itemsCarrito", model.asMap());
    }

    // Quita un producto del carrito (con la confirmación de eliminar)
    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminarItem(@PathVariable("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        carritoService.eliminarItem(carrito, idProducto);
        carritoService.guardarCarrito(session, carrito);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("venta.productoQuitado", null, Locale.getDefault()));
        return "redirect:/venta/carrito";
    }

    // Pantalla para cambiar la cantidad de un producto del carrito (como /carrito/modificar en Tienda)
    @GetMapping("/carrito/modificar/{idProducto}")
    public String modificar(@PathVariable("idProducto") Integer idProducto, HttpSession session,
            Model model, RedirectAttributes redirectAttributes) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        Item item = carritoService.buscarItem(carrito, idProducto);
        var producto = productoService.getProducto(idProducto).orElse(null);
        if (item == null || producto == null) {
            // El producto ya no está en el carrito (por ejemplo, se quitó en otra pestaña)
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("venta.error05", null, Locale.getDefault()));
            return "redirect:/venta/carrito";
        }
        // Se refresca el producto para mostrar las existencias de este momento, no las de cuando se agregó
        item.setProducto(producto);
        model.addAttribute("item", item);
        return "venta/modifica";
    }

    // Guarda la cantidad nueva (como /carrito/actualizar en Tienda). Se vuelve a validar el stock porque
    // el max del input se puede brincar desde el navegador.
    @PostMapping("/carrito/actualizar")
    public String actualizar(@RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer cantidad,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        var producto = idProducto == null ? null : productoService.getProducto(idProducto).orElse(null);
        String titulo = "todoOk";
        String mensaje;
        Object[] datos = null;
        if (producto == null || carritoService.buscarItem(carrito, idProducto) == null) {
            titulo = "error"; // El producto no existe o ya no está en el carrito
            mensaje = "venta.error05";
        } else if (cantidad == null || cantidad <= 0) {
            titulo = "error"; // La cantidad debe ser mayor a cero (para quitarlo está el botón Eliminar)
            mensaje = "venta.error01";
        } else if (cantidad > producto.getStockActual()) {
            titulo = "error"; // HU-17 criterio 2: no puede superar las existencias
            mensaje = "venta.error02";
            datos = new Object[]{producto.getNombreProducto(), producto.getStockActual()};
        } else {
            carritoService.actualizarCantidad(carrito, idProducto, cantidad);
            carritoService.guardarCarrito(session, carrito);
            mensaje = "venta.cantidadActualizada";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, datos, Locale.getDefault()));
        return "redirect:/venta/carrito";
    }

    // HU-17: confirma la venta del carrito para el cliente escogido
    @PostMapping("/confirmar")
    public String confirmar(@RequestParam(required = false) String cedulaCliente,
            HttpSession session, RedirectAttributes redirectAttributes) {
        // HU-20: el vendedor es el usuario conectado
        var actual = usuarioService.getUsuarioActual().orElse(null);
        String cedulaUsuario = actual == null ? null : actual.getCedulaUsuario();
        List<Item> carrito = carritoService.obtenerCarrito(session);
        String titulo = "todoOk";
        String mensaje = "venta.registrada";
        Object[] datos = null;
        if (carrito.isEmpty()) {
            titulo = "error"; // No hay productos en el carrito
            mensaje = "venta.error03";
        } else if (cedulaCliente == null || cedulaCliente.isBlank() || cedulaUsuario == null || cedulaUsuario.isBlank()) {
            titulo = "error"; // Falta el cliente o el vendedor
            mensaje = "venta.error04";
        } else if (!ventaService.getFaltantes(carrito).isEmpty()) {
            // HU-17 criterio 2: se impide la venta e indica el producto afectado y la cantidad disponible
            titulo = "error";
            mensaje = "venta.faltaStock";
            String detalle = "";
            for (Item item : ventaService.getFaltantes(carrito)) {
                detalle += (detalle.isEmpty() ? "" : "; ") + messageSource.getMessage("venta.faltante",
                        new Object[]{item.getProducto().getNombreProducto(), item.getCantidad(),
                            item.getProducto().getStockActual()}, Locale.getDefault());
            }
            datos = new Object[]{detalle};
            carritoService.guardarCarrito(session, carrito);
        } else {
            try {
                var factura = ventaService.registrarVenta(carrito, cedulaCliente, cedulaUsuario);
                carritoService.limpiarCarrito(session);
                // Igual que Tienda: se pasa el número de factura como Flash Attribute y se muestra su resumen
                redirectAttributes.addFlashAttribute("idFactura", factura.getIdFactura());
                redirectAttributes.addFlashAttribute("mensaje", messageSource.getMessage("venta.registrada",
                        new Object[]{factura.getVenta().getIdVenta(), factura.getIdFactura()}, Locale.getDefault()));
                return "redirect:/venta/verFactura";
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El cliente, el vendedor o un producto no existen o no están activos
                mensaje = "venta.error05";
            } catch (IllegalStateException e) {
                titulo = "error"; // El stock cambió mientras se confirmaba
                mensaje = "venta.error06";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // Error de la base de datos
                mensaje = "venta.error06";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, datos, Locale.getDefault()));
        return "redirect:/venta/carrito";
    }

    // Resumen de la factura recién generada, igual que /carrito/verFactura en Tienda (se imprime o guarda en PDF).
    // El número llega como Flash Attribute en el Model; si se abre la ruta directamente se vuelve al historial
    // (con @ModelAttribute Integer, como en Tienda, Spring intenta crear un Integer y da error 500).
    @GetMapping("/verFactura")
    public String verFactura(Model model) {
        if (!(model.getAttribute("idFactura") instanceof Integer idFactura)) {
            return "redirect:/venta/listado";
        }
        return factura(idFactura, model);
    }

    // Consulta e impresión de la factura de una venta del historial
    @GetMapping("/factura/{idFactura}")
    public String factura(@PathVariable("idFactura") Integer idFactura, Model model) {
        var factura = facturaService.getFactura(idFactura).orElse(null);
        if (factura == null) {
            return "redirect:/venta/listado";
        }
        model.addAttribute("factura", factura);
        // Datos de la funeraria para el encabezado de la factura (constantes empresa.*)
        model.addAttribute("empresa", constanteService.getEmpresa());
        return "venta/verFactura";
    }

    // HU-18 criterio 2: la factura no se modifica ni se elimina; solo se anula (cambio de estado) y su número
    // no se reutiliza. Al anularla, la venta queda «Anulada» y los productos vuelven al inventario.
    @PostMapping("/factura/anular")
    public String anularFactura(@RequestParam Integer idFactura, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "factura.anulada";
        try {
            facturaService.anular(idFactura);
        } catch (IllegalArgumentException e) {
            titulo = "error"; // La factura no existe
            mensaje = "factura.error01";
            redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
            return "redirect:/venta/listado";
        } catch (IllegalStateException e) {
            titulo = "error"; // La factura ya estaba anulada
            mensaje = "factura.error02";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, new Object[]{idFactura}, Locale.getDefault()));
        return "redirect:/venta/factura/" + idFactura;
    }
}
