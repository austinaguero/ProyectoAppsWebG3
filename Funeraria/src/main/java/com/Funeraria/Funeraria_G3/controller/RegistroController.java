package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.domain.Usuario;
import com.Funeraria.Funeraria_G3.service.FirebaseStorageService;
import com.Funeraria.Funeraria_G3.service.RegistroService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

// HU-20: registro de usuarios con activación por correo y «recordar contraseña» (igual que RegistroController
// en Tienda). Son rutas públicas (/registro/**).
@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;
    private final MessageSource messageSource;

    // Formulario público para que alguien pida una cuenta
    @GetMapping("/nuevo")
    public String nuevo() {
        return "registro/nuevo";
    }

    // Formulario para pedir de nuevo el correo de activación
    @GetMapping("/recordar")
    public String recordar() {
        return "registro/recordar";
    }

    // Recibe el registro. Si falta algo obligatorio se corta aquí; lo demás (duplicados, envío
    // del correo) lo resuelve RegistroService y deja el resultado en el model.
    @PostMapping("/crearUsuario")
    public String crearUsuario(Usuario usuario,
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(defaultValue = "") String apellido1,
            @RequestParam(required = false) String apellido2,
            @RequestParam(defaultValue = "") String correo,
            Model model) {
        if (usuario.getCedulaUsuario() == null || usuario.getCedulaUsuario().isBlank()
                || usuario.getUsuario() == null || usuario.getUsuario().isBlank()
                || nombre.isBlank() || apellido1.isBlank() || correo.isBlank()) {
            // Faltan datos del registro
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
            model.addAttribute("mensaje", messageSource.getMessage("registro.error01", null, Locale.getDefault()));
            return "registro/salida";
        }
        registroService.crearUsuario(model, usuario, nombre, apellido1, apellido2, correo);
        return "registro/salida";
    }

    // Enlace del correo: si la clave temporal es válida muestra el formulario para escoger la contraseña
    @GetMapping("/activacion/{usuario}/{id}")
    public String activacion(@PathVariable("usuario") String usuario, @PathVariable("id") String id, Model model) {
        registroService.activar(model, usuario, id);
        return model.containsAttribute("usuario") ? "registro/activa" : "registro/salida";
    }

    // El usuario escoge su contraseña definitiva. Mínimo 8 caracteres y que coincida con la confirmación
    @PostMapping("/activar")
    public String activar(@RequestParam String usuario, @RequestParam String clave,
            @RequestParam(defaultValue = "") String contrasena,
            @RequestParam(defaultValue = "") String confirmacion,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile, Model model) {
        String error = null;
        if (contrasena.length() < 8 || !contrasena.equals(confirmacion)) {
            error = "registro.error02"; // La contraseña es muy corta o no coincide con la confirmación
        } else if (!FirebaseStorageService.isImagenValida(imagenFile)) {
            error = "producto.error05"; // La foto no es una imagen o supera los 512 Kb
        }
        if (error != null) {
            // Se vuelve a mostrar el formulario con el mensaje
            registroService.activar(model, usuario, clave);
            model.addAttribute("error", messageSource.getMessage(error, null, Locale.getDefault()));
            return model.containsAttribute("usuario") ? "registro/activa" : "registro/salida";
        }
        registroService.activar(model, usuario, clave, contrasena, imagenFile);
        return "registro/salida";
    }

    // Vuelve a mandar el correo con una clave temporal nueva
    @PostMapping("/recordarUsuario")
    public String recordarUsuario(@RequestParam(defaultValue = "") String usuario,
            @RequestParam(defaultValue = "") String correo, Model model) {
        registroService.recordarUsuario(model, usuario, correo);
        return "registro/salida";
    }
}
