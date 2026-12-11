package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.*;

// HU-20: constante del sistema (igual que Constante en Tienda), por ejemplo servidor.http para los correos
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_constantes_tb")
public class Constante implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_constante")
    private Integer idConstante;

    @Column(nullable = false, length = 25)
    @NotBlank(message = "El atributo no puede estar vacío.")
    @Size(max = 25, message = "El atributo no puede tener más de 25 caracteres.")
    private String atributo;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "El valor no puede estar vacío.")
    @Size(max = 150, message = "El valor no puede tener más de 150 caracteres.")
    private String valor;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
