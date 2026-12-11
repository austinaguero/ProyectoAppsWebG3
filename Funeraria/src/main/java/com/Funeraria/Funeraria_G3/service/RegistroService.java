package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Usuario;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

// HU-20: registro de usuarios con activación por correo y «recordar contraseña» (igual que RegistroService
// en Tienda). El usuario registrado queda sin roles hasta que el administrador se los asigne.
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    // Servidor de los enlaces de los correos (constante servidor.http, como en Tienda)
    private String getServidor() {
        var constante = constanteService.findByAtributo("servidor.http");
        return constante.isPresent() ? constante.get().getValor() : "http://localhost:8092";
    }

    //Este método se usa en el enlace del correo enviado: busca el usuario «Pendiente» con esa clave temporal
    public Model activar(Model model, String usuario, String clave) {
        var registro = usuarioService.getUsuarioPendiente(usuario, clave);
        if (registro.isPresent()) {
            model.addAttribute("usuario", registro.get());
            model.addAttribute("clave", clave);
        } else {
            model.addAttribute("titulo", mensaje("registro.activar"));
            model.addAttribute("mensaje", mensaje("registro.activar.error"));
        }
        return model;
    }

    //Este método es el que finalmente activa el usuario con la contraseña que escogió (y su foto, si subió una)
    public Model activar(Model model, String usuario, String clave, String contrasena, MultipartFile imagenFile) {
        try {
            boolean fotoOk = usuarioService.activar(usuario, clave, contrasena, imagenFile);
            model.addAttribute("mensaje", mensaje(fotoOk ? "registro.activado" : "registro.activadoSinFoto"));
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", mensaje("registro.activar.error"));
        }
        model.addAttribute("titulo", mensaje("registro.activar"));
        return model;
    }

    // Crea el usuario «Pendiente» y le envía el correo con el enlace para activarlo
    public Model crearUsuario(Model model, Usuario usuario, String nombre, String apellido1, String apellido2,
            String correo) {
        String texto;
        boolean existe = usuarioService.getUsuario(usuario.getCedulaUsuario().trim()).isPresent()
                || usuarioService.getUsuarioPorUsuarioOCorreo(usuario.getUsuario(), correo).isPresent();
        if (existe) {
            texto = mensaje("registro.mensaje.usuario.o.correo", usuario.getUsuario(), correo);
        } else {
            String clave = demeClave();
            usuarioService.crearPendiente(usuario, nombre, apellido1, apellido2, correo, clave);
            try {
                enviaCorreo(correo, nombre + " " + apellido1, usuario.getUsuario().trim(), clave,
                        "registro.mensaje.activacion", "registro.correo.activar");
                texto = mensaje("registro.mensaje.activacion.ok", correo);
            } catch (MessagingException | MailException e) {
                log.error("No se pudo enviar el correo de activación: " + e);
                texto = mensaje("registro.registrado.nocorreo");
            }
        }
        model.addAttribute("titulo", mensaje("registro.activar"));
        model.addAttribute("mensaje", texto);
        return model;
    }

    // «Recordar contraseña»: para usuarios activos y para los «Pendiente» que no recibieron o perdieron el enlace
    // de activación (se les envía uno nuevo). Un usuario desactivado por el administrador no puede reactivarse.
    public Model recordarUsuario(Model model, String usuario, String correo) {
        String texto;
        var registro = usuarioService.getUsuarioPorUsuarioOCorreo(usuario, correo);
        String estado = registro.isPresent() ? registro.get().getEstado().getNombreEstado() : "";
        if ("Activo".equals(estado) || "Pendiente".equals(estado)) {
            var encontrado = registro.get();
            var correos = encontrado.getPersona().getCorreos();
            if (correos == null || correos.isEmpty()) {
                texto = mensaje("registro.nocorreo");
            } else {
                String destino = correos.get(0).getNombreCorreo();
                String clave = demeClave();
                usuarioService.ponerPendiente(encontrado, clave);
                try {
                    enviaCorreo(destino, encontrado.getPersona().getNombreCompleto(), encontrado.getUsuario(), clave,
                            "registro.mensaje.recordar", "registro.correo.recordar");
                    texto = mensaje("registro.mensaje.recordar.ok", destino);
                } catch (MessagingException | MailException e) {
                    log.error("No se pudo enviar el correo de recuperación: " + e);
                    texto = mensaje("registro.nocorreo");
                }
            }
        } else {
            texto = mensaje("registro.recordar.noExiste");
        }
        model.addAttribute("titulo", mensaje("registro.recordar.us"));
        model.addAttribute("mensaje", texto);
        return model;
    }

    // Clave temporal de 40 caracteres para el enlace del correo (como demeClave en Tienda)
    private String demeClave() {
        String tira = "ABCDEFGHIJKLMNOPQRSTUXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom azar = new SecureRandom();
        String clave = "";
        for (int i = 0; i < 40; i++) {
            clave += tira.charAt(azar.nextInt(tira.length()));
        }
        return clave;
    }

    // Arma el correo con los textos de messages.properties (asunto y cuerpo) y lo manda.
    // El cuerpo lleva el nombre, el link al servidor, el usuario y la clave temporal.
    private void enviaCorreo(String para, String nombre, String usuario, String clave, String claveAsunto,
            String claveCuerpo) throws MessagingException {
        String cuerpo = mensaje(claveCuerpo, nombre, getServidor(), usuario, clave);
        correoService.enviarCorreoHtml(para, mensaje(claveAsunto), cuerpo);
    }

    // Lee un texto de messages.properties y le pone los valores en {0}, {1}...
    private String mensaje(String clave, Object... datos) {
        return messageSource.getMessage(clave, datos.length == 0 ? null : datos, Locale.getDefault());
    }
}
