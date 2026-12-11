package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.MovimientoInventario;
import com.Funeraria.Funeraria_G3.service.InventarioService;
import com.Funeraria.Funeraria_G3.service.ProductoService;
import com.Funeraria.Funeraria_G3.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU-14: existencias del almacén y registro de entradas de productos (menú «Inventario»)
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/inventario")
public class InventarioController {

    private final InventarioService inventarioService;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // Una sola pantalla con pestañas: productos, movimientos y alertas de stock
    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("estadosProducto", productoService.getEstadosProducto());
        model.addAttribute("movimientos", inventarioService.getMovimientos());
        // HU-16: alertas de stock mínimo activas y su historial
        model.addAttribute("alertasActivas", inventarioService.getAlertasActivas());
        model.addAttribute("alertas", inventarioService.getAlertas());
        return "inventario/listado";
    }

    // HU-14: registra la entrada de un producto al almacén
    @PostMapping("/guardar")
    public String guardar(@Valid MovimientoInventario movimiento, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        // Desde el formulario llegan solo los ids de los selects; el responsable es el usuario conectado (HU-20)
        movimiento.setUsuario(usuarioService.getUsuarioActual().orElse(null));
        boolean faltaProducto = movimiento.getProducto() == null || movimiento.getProducto().getIdProducto() == null;
        boolean faltaUsuario = movimiento.getUsuario() == null || movimiento.getUsuario().getCedulaUsuario() == null
                || movimiento.getUsuario().getCedulaUsuario().isBlank();
        String titulo = "todoOk";
        String mensaje = "inventario.agregado";
        Object[] datos = null;
        if (movimiento.getCantidad() == null || movimiento.getCantidad() <= 0) {
            titulo = "error"; // La cantidad a ingresar debe ser mayor a cero (HU-14 criterio 2)
            mensaje = "inventario.error01";
        } else if (bindingResult.hasErrors() || faltaProducto || faltaUsuario) {
            titulo = "error"; // Falta el producto, el documento de soporte o el responsable
            mensaje = "inventario.error02";
        } else {
            try {
                inventarioService.registrarEntrada(movimiento);
                datos = new Object[]{movimiento.getCantidad(), movimiento.getProducto().getNombreProducto(),
                    movimiento.getProducto().getStockActual()};
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El producto o el responsable no existen
                mensaje = "inventario.error03";
            } catch (IllegalStateException e) {
                titulo = "error"; // El producto no está activo
                mensaje = "inventario.error04";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // Error de la base de datos
                mensaje = "inventario.error05";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, datos, Locale.getDefault()));
        return "redirect:/inventario/listado";
    }
}
