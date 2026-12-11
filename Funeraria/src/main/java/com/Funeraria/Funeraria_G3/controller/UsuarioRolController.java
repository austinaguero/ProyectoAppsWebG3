package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Rol;
import com.Funeraria.Funeraria_G3.service.UsuarioService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU-20: permisos, es decir los roles asignados a un usuario (igual que UsuarioRolController en Tienda)
@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario_rol")
public class UsuarioRolController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // 1. Vista inicial (sin usuario)
    @GetMapping("/mantenimiento")
    public String mantenimiento(Model model) {
        // Se inicializan listas vacías para evitar errores de Thymeleaf
        model.addAttribute("rolesAsignados", Collections.emptySet());
        model.addAttribute("rolesDisponibles", Collections.emptyList());
        return "usuario_rol/mantenimiento";
    }

    // 2. Busca el usuario y muestra sus roles y los que tiene disponibles
    @GetMapping("/buscar")
    public String buscarUsuario(@RequestParam("usuario") String usuario, Model model) {
        var registro = usuarioService.getUsuarioPorUsuario(usuario.trim()).orElse(null);
        model.addAttribute("usuario", registro);
        model.addAttribute("buscado", usuario);
        if (registro != null) {
            // Roles disponibles: los que el usuario todavía no tiene
            List<Rol> rolesDisponibles = new ArrayList<>();
            for (Rol rol : usuarioService.getRoles()) {
                boolean asignado = false;
                for (Rol suyo : registro.getRoles()) {
                    if (suyo.getIdRol().equals(rol.getIdRol())) {
                        asignado = true;
                    }
                }
                if (!asignado) {
                    rolesDisponibles.add(rol);
                }
            }
            model.addAttribute("rolesAsignados", registro.getRoles());
            model.addAttribute("rolesDisponibles", rolesDisponibles);
        } else {
            model.addAttribute("rolesAsignados", Collections.emptySet());
            model.addAttribute("rolesDisponibles", Collections.emptyList());
        }
        return "usuario_rol/mantenimiento";
    }

    // 3. Agrega un rol al usuario
    @PostMapping("/agregar")
    public String agregarRol(@RequestParam String usuario, @RequestParam Integer idRol,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.asignarRol(usuario, idRol);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error06", null, Locale.getDefault()));
        }
        // Redirige al /buscar para recargar los datos del usuario actualizado
        return "redirect:/usuario_rol/buscar?usuario=" + usuario;
    }

    // 4. Quita un rol al usuario
    @PostMapping("/eliminar")
    public String eliminarRol(@RequestParam String usuario, @RequestParam Integer idRol,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminarRol(usuario, idRol);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error06", null, Locale.getDefault()));
        }
        return "redirect:/usuario_rol/buscar?usuario=" + usuario;
    }
}
