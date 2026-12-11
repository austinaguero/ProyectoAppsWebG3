package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Constante;
import com.Funeraria.Funeraria_G3.service.ConstanteService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU-20: mantenimiento de constantes del sistema (igual que ConstanteController en Tienda); solo el Administrador
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    // Mantenimiento de constantes (solo Administrador)
    @GetMapping("/listado")
    public String listado(Model model) {
        var lista = constanteService.getConstantes();
        model.addAttribute("constantes", lista);
        model.addAttribute("totalConstantes", lista.size());
        return "constante/listado";
    }

    // Agrega o modifica según venga o no el idConstante
    @PostMapping("/guardar")
    public String guardar(@Valid Constante constante, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = constante.getIdConstante() == null ? "constante.agregada" : "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error"; // Falta el atributo o el valor
            mensaje = "constante.error04";
        } else if (!constanteService.isValorValido(constante)) {
            titulo = "error"; // Una constante de las reglas del negocio necesita un número válido
            mensaje = "constante.error06";
        } else {
            try {
                constanteService.save(constante);
            } catch (IllegalArgumentException e) {
                titulo = "error"; // La constante a modificar no existe
                mensaje = "constante.error01";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // El atributo ya existe (UNIQUE de la base)
                mensaje = "constante.error05";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/constante/listado";
    }

    // Elimina la constante y vuelve al listado con el mensaje de resultado
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idConstante, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            constanteService.delete(idConstante);
        } catch (IllegalArgumentException e) {
            titulo = "error"; // Captura la excepción de argumento inválido para el mensaje de "no existe"
            detalle = "constante.error01";
        } catch (IllegalStateException e) {
            titulo = "error"; // Captura la excepción de estado ilegal para el mensaje de "datos asociados"
            detalle = "constante.error02";
        } catch (Exception e) {
            titulo = "error";  // Captura cualquier otra excepción inesperada
            detalle = "constante.error03";
            log.error("" + e);
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/constante/listado";
    }
}
