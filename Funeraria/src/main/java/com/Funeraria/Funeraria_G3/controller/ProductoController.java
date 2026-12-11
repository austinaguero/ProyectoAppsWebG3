package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Producto;
import com.Funeraria.Funeraria_G3.service.FirebaseStorageService;
import com.Funeraria.Funeraria_G3.service.ProductoService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Mantenimiento de productos del inventario; el listado está en la pantalla de Inventario
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final MessageSource messageSource;

    // Agrega o modifica según venga o no el idProducto
    @PostMapping("/guardar")
    public String guardar(@Valid Producto producto, BindingResult bindingResult,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = producto.getIdProducto() == null ? "producto.agregado" : "mensaje.actualizado";
        // Desde el formulario llega solo el id del estado
        boolean faltaEstado = producto.getEstado() == null || producto.getEstado().getIdEstado() == null;
        if (bindingResult.hasErrors() || faltaEstado) {
            titulo = "error"; // Falta algún dato, el precio no es mayor a 0 o el stock mínimo es negativo
            mensaje = "producto.error01";
        } else if (!FirebaseStorageService.isImagenValida(imagenFile)) {
            titulo = "error"; // El archivo no es una imagen o supera los 512 Kb
            mensaje = "producto.error05";
        } else {
            try {
                if (!productoService.save(producto, imagenFile)) {
                    titulo = "error"; // El producto se guardó, pero Firebase no recibió la imagen
                    mensaje = "producto.imagenNoSubida";
                }
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El estado no es válido o el producto a modificar no existe
                mensaje = "producto.error02";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // Error de la base de datos
                mensaje = "producto.error03";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/inventario/listado";
    }

    // Borra el producto si no tiene movimientos; si tiene, se muestra el error y lo que queda es inactivarlo
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            productoService.delete(idProducto);
        } catch (IllegalArgumentException e) {
            titulo = "error"; // Captura la excepción de argumento inválido para el mensaje de "no existe"
            detalle = "producto.error02";
        } catch (IllegalStateException e) {
            titulo = "error"; // Captura la excepción de estado ilegal para el mensaje de "datos asociados"
            detalle = "producto.error04";
        } catch (Exception e) {
            titulo = "error";  // Captura cualquier otra excepción inesperada
            detalle = "producto.error03";
            log.error("" + e);
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/inventario/listado";
    }
}
