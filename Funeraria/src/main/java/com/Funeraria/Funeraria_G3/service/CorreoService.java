package com.Funeraria.Funeraria_G3.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

// HU-20: envío de los correos de activación y de recuperación (igual que CorreoService en Tienda)
@Service
@RequiredArgsConstructor
public class CorreoService {

    private final JavaMailSender mailSender;

    // Manda un correo con cuerpo HTML usando la cuenta SMTP de application.properties.
    // «true» en setText es lo que hace que el cliente de correo lo muestre como HTML y no como texto.
    public void enviarCorreoHtml(String para, String asunto, String contenido) throws MessagingException {
        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper correo = new MimeMessageHelper(mensaje, true);

        correo.setTo(para);
        correo.setSubject(asunto);
        correo.setText(contenido, true);
        mailSender.send(mensaje);
    }
}
