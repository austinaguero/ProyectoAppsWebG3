package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;
import lombok.*;

// Datos personales compartidos: clientes, fallecidos y usuarios se enlazan aquí por la cédula.
// Así una misma persona no se duplica si es cliente y además usuario del sistema.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_personas_tb")
public class Persona implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(length = 20)
    private String cedula;

    @Column(length = 100)
    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Column(name = "apellido_1", length = 100)
    @NotBlank
    @Size(max = 100)
    private String apellido1;

    @Column(name = "apellido_2", length = 100)
    @Size(max = 100)
    private String apellido2;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    // Relación de uno a muchos con la clase Direccion (domicilio de la persona)
    // Sin "cascade" ni "orphanRemoval" para evitar la propagación de operaciones.
    @OneToMany(mappedBy = "persona")
    private List<Direccion> direcciones;

    // Relaciones de uno a muchos con los teléfonos y correos de contacto de la persona
    // Sin "cascade" ni "orphanRemoval" para evitar la propagación de operaciones.
    @OneToMany(mappedBy = "persona")
    private List<Telefono> telefonos;

    @OneToMany(mappedBy = "persona")
    private List<Correo> correos;

    // Nombre y apellidos juntos para mostrar en listados y selects
    public String getNombreCompleto() {
        return String.join(" ",
                nombre != null ? nombre : "",
                apellido1 != null ? apellido1 : "",
                apellido2 != null ? apellido2 : "").trim();
    }
}
