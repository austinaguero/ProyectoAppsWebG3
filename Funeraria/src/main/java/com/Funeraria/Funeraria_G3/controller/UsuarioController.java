package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Usuario;
import com.Funeraria.Funeraria_G3.service.FirebaseStorageService;
import com.Funeraria.Funeraria_G3.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU-20: mantenimiento de usuarios (igual que UsuarioController en Tienda); solo el Administrador
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // Usuarios con sus roles; los roles también van para los checkboxes del modal
    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("roles", usuarioService.getRoles());
        return "usuario/listado";
    }

    // HU-20 criterio 1: crea o modifica un usuario, le asigna sus roles y valida que el nombre de usuario no esté
    // repetido. Los datos personales y el correo llegan aparte, como en Tienda la imagen (imagenFile).
    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult,
            @RequestParam(defaultValue = "false") boolean editar,
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(defaultValue = "") String apellido1,
            @RequestParam(required = false) String apellido2,
            @RequestParam(defaultValue = "") String correo,
            @RequestParam(required = false) List<Integer> idRoles,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            HttpSession session, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = editar ? "mensaje.actualizado" : "usuario.agregado";
        var mismoUsuario = bindingResult.hasErrors() ? null
                : usuarioService.getUsuarioPorUsuario(usuario.getUsuario().trim()).orElse(null);
        if (bindingResult.hasErrors() || nombre.isBlank() || apellido1.isBlank()) {
            titulo = "error"; // Falta la cédula, el nombre, el primer apellido o el nombre de usuario
            mensaje = "usuario.error01";
        } else if (idRoles == null || idRoles.isEmpty()) {
            titulo = "error"; // Debe tener al menos un rol (HU-20 criterio 1)
            mensaje = "usuario.error02";
        } else if (mismoUsuario != null && !mismoUsuario.getCedulaUsuario().equals(usuario.getCedulaUsuario().trim())) {
            titulo = "error"; // El nombre de usuario ya lo usa otra persona (HU-20 criterio 1)
            mensaje = "usuario.error03";
        } else if (!editar && usuarioService.getUsuario(usuario.getCedulaUsuario().trim()).isPresent()) {
            titulo = "error"; // Esa cédula ya tiene un usuario
            mensaje = "usuario.error04";
        } else if (!editar && (usuario.getContrasena() == null || usuario.getContrasena().length() < 8)) {
            titulo = "error"; // Un usuario nuevo necesita una contraseña de al menos 8 caracteres
            mensaje = "usuario.error05";
        } else if (editar && usuario.getContrasena() != null && !usuario.getContrasena().isEmpty()
                && usuario.getContrasena().length() < 8) {
            titulo = "error"; // La contraseña nueva es muy corta
            mensaje = "usuario.error05";
        } else if (!FirebaseStorageService.isImagenValida(imagenFile)) {
            titulo = "error"; // La foto no es una imagen o supera los 512 Kb
            mensaje = "producto.error05";
        } else {
            try {
                if (!usuarioService.save(usuario, nombre, apellido1, apellido2, correo, idRoles, !editar, imagenFile)) {
                    titulo = "error"; // El usuario se guardó, pero Firebase no recibió la foto
                    mensaje = "usuario.imagenNoSubida";
                }
                // Si el administrador cambió su propia foto, se refresca la del menú sin volver a iniciar sesión
                var actual = usuarioService.getUsuarioActual().orElse(null);
                if (actual != null && actual.getCedulaUsuario().equals(usuario.getCedulaUsuario().trim())) {
                    session.setAttribute("imagenUsuario", actual.getRutaImagen());
                }
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El usuario a modificar no existe o falta la contraseña
                mensaje = "usuario.error06";
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; // La base rechazó el nombre de usuario o el correo repetidos
                mensaje = "usuario.error03";
                log.error("" + e);
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }

    // HU-20 criterio 2: desactiva (eliminación lógica) o vuelve a activar un usuario. Un usuario desactivado no
    // puede iniciar sesión y se conserva el historial de lo que hizo. No se puede desactivar el propio usuario.
    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam String cedulaUsuario, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "usuario.estadoActualizado";
        var actual = usuarioService.getUsuarioActual().orElse(null);
        if (actual != null && actual.getCedulaUsuario().equals(cedulaUsuario)) {
            titulo = "error"; // No puede desactivarse a sí mismo
            mensaje = "usuario.error07";
        } else {
            try {
                usuarioService.cambiarEstado(cedulaUsuario);
            } catch (IllegalArgumentException e) {
                titulo = "error"; // El usuario no existe
                mensaje = "usuario.error06";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }
}
