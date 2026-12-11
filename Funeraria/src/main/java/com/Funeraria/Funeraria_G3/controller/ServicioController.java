package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Servicio;
import com.Funeraria.Funeraria_G3.domain.ServicioProducto;
import com.Funeraria.Funeraria_G3.service.FallecidoService;
import com.Funeraria.Funeraria_G3.service.ProductoService;
import com.Funeraria.Funeraria_G3.service.ServicioService;
import com.Funeraria.Funeraria_G3.service.TipoServicioService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Servicios funerarios (/servicio) y su lista de productos (HU-15). Personal operativo.
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/servicio")
public class ServicioController {

    private final ServicioService servicioService;
    private final FallecidoService fallecidoService;
    private final TipoServicioService tipoServicioService;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // Servicios registrados, fallecidos activos y tipos de servicio para el modal
    @GetMapping("/listado")
    public String listado(Model model) {
        var servicios = servicioService.getServicios(false);
        model.addAttribute("servicios", servicios);
        model.addAttribute("totalServicios", servicios.size());
        model.addAttribute("fallecidos", fallecidoService.getFallecidos(true));
        model.addAttribute("tiposServicio", tipoServicioService.getTiposServicio(true));
        return "servicio/listado";
    }

    // Agrega o modifica según venga o no el idServicio
    @PostMapping("/guardar")
    public String guardar(@Valid Servicio servicio, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = servicio.getIdServicio() == null ? "servicio.agregado" : "mensaje.actualizado";
        // Desde el formulario llegan solo los ids de los selects
        boolean faltaFallecido = servicio.getFallecido() == null || servicio.getFallecido().getCedulaFallecido() == null
                || servicio.getFallecido().getCedulaFallecido().isBlank();
        boolean faltaTipo = servicio.getTipoServicio() == null || servicio.getTipoServicio().getIdTipoServicio() == null;
        if (bindingResult.hasErrors() || faltaFallecido || faltaTipo) {
            titulo = "error"; // Falta el fallecido o el tipo de servicio
            mensaje = "servicio.error01";
        } else {
            try {
                servicioService.save(servicio);
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El servicio a modificar no existe
                mensaje = "servicio.error03";
            } catch (IllegalStateException e) {
                titulo = "error"; // Tiene sepelio y se intentó cambiar el fallecido
                mensaje = "servicio.error05";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // El fallecido o el tipo de servicio no existen
                mensaje = "servicio.error02";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/servicio/listado";
    }

    // No se puede borrar un servicio con sepelio o productos; se avisa con el mensaje de error
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idServicio, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            servicioService.delete(idServicio);
        } catch (IllegalArgumentException e) {
            titulo = "error"; // Captura la excepción de argumento inválido para el mensaje de "no existe"
            detalle = "servicio.error03";
        } catch (IllegalStateException e) {
            titulo = "error"; // Captura la excepción de estado ilegal para el mensaje de "datos asociados"
            detalle = "servicio.error04";
        } catch (Exception e) {
            titulo = "error";  // Captura cualquier otra excepción inesperada
            detalle = "servicio.error02";
            log.error("" + e);
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/servicio/listado";
    }

    // HU-15: orden de servicio con la lista de productos e insumos que requiere el servicio
    @GetMapping("/productos/{idServicio}")
    public String productos(@PathVariable("idServicio") Integer idServicio, Model model,
            RedirectAttributes redirectAttributes) {
        var servicio = servicioService.getServicio(idServicio).orElse(null);
        if (servicio == null) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("servicio.error03", null, Locale.getDefault()));
            return "redirect:/servicio/listado";
        }
        var productos = servicioService.getProductos(idServicio);
        model.addAttribute("servicio", servicio);
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("descontado", servicioService.isDescontado(servicio));
        model.addAttribute("productosActivos", productoService.getProductos(true));
        model.addAttribute("estadosEjecucion", servicioService.getEstadosEjecucion());
        return "servicio/productos";
    }

    // HU-15: agrega un producto con su cantidad a la lista del servicio
    @PostMapping("/productos/agregar")
    public String agregarProducto(@Valid ServicioProducto servicioProducto, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        // Desde el formulario llegan solo los ids del servicio y del producto
        boolean faltaProducto = servicioProducto.getProducto() == null
                || servicioProducto.getProducto().getIdProducto() == null;
        Integer idServicio = servicioProducto.getServicio() != null ? servicioProducto.getServicio().getIdServicio() : null;
        String titulo = "todoOk";
        String mensaje = "servicio.productoAgregado";
        Object[] datos = null;
        var producto = faltaProducto ? null
                : productoService.getProducto(servicioProducto.getProducto().getIdProducto()).orElse(null);
        if (idServicio == null) {
            titulo = "error"; // No llegó el servicio
            mensaje = "servicio.error03";
        } else if (bindingResult.hasErrors() || faltaProducto) {
            titulo = "error"; // Falta el producto o la cantidad no es mayor a cero
            mensaje = "servicio.error06";
        } else if (servicioService.getServicioProducto(idServicio, servicioProducto.getProducto().getIdProducto()).isPresent()) {
            titulo = "error"; // El producto ya está en la lista: cada producto se agrega una sola vez
            mensaje = "servicio.error11";
        } else if (producto != null && servicioProducto.getCantidad() > producto.getStockActual()) {
            titulo = "error"; // La cantidad no puede superar el stock disponible del producto
            mensaje = "servicio.error12";
            datos = new Object[]{producto.getNombreProducto(), producto.getStockActual()};
        } else {
            try {
                servicioService.agregarProducto(servicioProducto);
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El servicio o el producto no existen, o el producto no está activo
                mensaje = "servicio.error07";
            } catch (IllegalStateException e) {
                titulo = "error"; // Los productos ya se descontaron del inventario
                mensaje = "servicio.error08";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // La base rechazó el producto repetido (UNIQUE)
                mensaje = "servicio.error11";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, datos, Locale.getDefault()));
        return idServicio == null ? "redirect:/servicio/listado" : "redirect:/servicio/productos/" + idServicio;
    }

    // HU-15: quita un producto de la lista del servicio (con la confirmación de eliminar)
    @PostMapping("/productos/eliminar")
    public String quitarProducto(@RequestParam Integer idServicioProducto, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        // Se vuelve a la orden del servicio al que pertenece el producto
        var registro = servicioService.getServicioProducto(idServicioProducto).orElse(null);
        if (registro == null) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("servicio.error07", null, Locale.getDefault()));
            return "redirect:/servicio/listado";
        }
        Integer idServicio = registro.getServicio().getIdServicio();
        try {
            servicioService.quitarProducto(idServicioProducto);
        } catch (IllegalArgumentException e) {
            titulo = "error"; // El producto no está en la lista del servicio
            detalle = "servicio.error07";
        } catch (IllegalStateException e) {
            titulo = "error"; // Los productos ya se descontaron del inventario
            detalle = "servicio.error08";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/servicio/productos/" + idServicio;
    }

    // HU-15: cambia el servicio a «En Ejecución» o «Completado» y descuenta sus productos del inventario
    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer idServicio,
            @RequestParam(required = false) Integer idEstado,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "servicio.estadoActualizado";
        Object[] datos = null;
        var servicio = servicioService.getServicio(idServicio).orElse(null);
        // HU-20: el responsable del cambio de estado es el usuario conectado
        var actual = usuarioService.getUsuarioActual().orElse(null);
        String cedulaUsuario = actual == null ? null : actual.getCedulaUsuario();
        if (idEstado == null || cedulaUsuario == null || cedulaUsuario.isBlank()) {
            titulo = "error"; // Falta el nuevo estado o el responsable
            mensaje = "servicio.error09";
        } else if (servicio != null && !servicioService.isDescontado(servicio)
                && !servicioService.getFaltantes(idServicio).isEmpty()) {
            // HU-15 criterio 2: falta existencia de algún producto, se bloquea el cambio de estado
            titulo = "error";
            mensaje = "servicio.faltaStock";
            String detalle = "";
            for (ServicioProducto sp : servicioService.getFaltantes(idServicio)) {
                detalle += (detalle.isEmpty() ? "" : "; ") + messageSource.getMessage("servicio.faltante",
                        new Object[]{sp.getProducto().getNombreProducto(), sp.getCantidad(),
                            sp.getProducto().getStockActual()}, Locale.getDefault());
            }
            datos = new Object[]{detalle};
        } else {
            try {
                // Si los productos ya se habían descontado (de «En Ejecución» a «Completado») no se vuelven a descontar
                if (servicio != null && servicioService.isDescontado(servicio)) {
                    mensaje = "servicio.estadoSinDescuento";
                }
                servicioService.cambiarEstado(idServicio, idEstado, cedulaUsuario);
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El servicio, el estado o el responsable no son válidos
                mensaje = "servicio.error09";
            } catch (IllegalStateException e) {
                titulo = "error"; // El servicio ya está en ese estado o ya fue completado
                mensaje = "servicio.error10";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, datos, Locale.getDefault()));
        return "redirect:/servicio/productos/" + idServicio;
    }
}
