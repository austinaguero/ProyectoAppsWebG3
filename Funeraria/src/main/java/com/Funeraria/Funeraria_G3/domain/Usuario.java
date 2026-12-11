package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import lombok.*;

// HU-20: usuario del sistema; inicia sesión con Spring Security (igual que Usuario en Tienda)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_usuarios_tb")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    // La cédula del usuario es la de la persona; también llega desde los selects de responsable
    @Id
    @NotBlank
    @Column(name = "cedula_usuario", length = 20)
    private String cedulaUsuario;

    // Nombre de usuario para iniciar sesión (único)
    @Column(nullable = false, length = 50)
    @NotBlank
    @Size(max = 50)
    private String usuario;

    // Contraseña cifrada con BCrypt (o la clave temporal mientras el usuario está «Pendiente» de activar)
    @Column(nullable = false, length = 255)
    private String contrasena;

    private LocalDate fechaCreacion;

    // Foto del usuario en Firebase Storage (URL firmada), como rutaImagen del usuario en Tienda
    @Column(length = 1024)
    private String rutaImagen;

    // La cédula del usuario es la misma de la persona
    @ManyToOne
    @JoinColumn(name = "cedula_usuario", insertable = false, updatable = false)
    private Persona persona;

    // «Activo», «Inactivo» (desactivado, no inicia sesión) o «Pendiente» (por activar desde el correo)
    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    // Relación de muchos a muchos con los roles del usuario (como usuario_rol en Tienda)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "fide_usuario_rol_tb",
            joinColumns = @JoinColumn(name = "cedula_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> roles = new HashSet<>();
}
