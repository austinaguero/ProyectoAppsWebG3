package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

// Teléfono de contacto de una persona (HU-13: contacto del cliente en el reporte de morosidad)
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_telefono_tb")
public class Telefono implements Serializable {

    private static final long serialVersionUID = 1L;

    // En la base la llave es (cedula, num_telefono); aquí solo se consulta
    @Id
    @Column(name = "num_telefono", length = 20)
    private String numTelefono;

    @ManyToOne
    @JoinColumn(name = "cedula")
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
