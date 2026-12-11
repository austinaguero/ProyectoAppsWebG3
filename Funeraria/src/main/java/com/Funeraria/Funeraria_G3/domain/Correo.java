package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

// Correo de contacto de una persona (HU-13: contacto del cliente en el reporte de morosidad)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_correo_tb")
public class Correo implements Serializable {

    private static final long serialVersionUID = 1L;

    // En la base la llave es (cedula, nombre_correo); aquí solo se consulta
    @Id
    @Column(name = "nombre_correo", length = 100)
    private String nombreCorreo;

    @ManyToOne
    @JoinColumn(name = "cedula")
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
