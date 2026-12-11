package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

// Catálogo de estados que comparten casi todas las tablas (Activo, Inactivo, Pendiente,
// Pagada, Disponible, Reservada, Anulada...). Por eso los servicios buscan el estado por nombre.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_estado_tb")
public class Estado implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_estado")
    private Integer idEstado;

    @Column(length = 100)
    private String nombreEstado;
}
