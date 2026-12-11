package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

// HU-20: ruta del sistema y el rol que exige (igual que Ruta en Tienda); la lee SecurityConfig
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_rutas_tb")
public class Ruta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ruta")
    private Integer idRuta;

    @Column(nullable = false, length = 100)
    private String ruta;

    // false: ruta pública; true: solo los usuarios con el rol indicado
    private boolean requiereRol;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol")
    private Rol rol;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;
}
