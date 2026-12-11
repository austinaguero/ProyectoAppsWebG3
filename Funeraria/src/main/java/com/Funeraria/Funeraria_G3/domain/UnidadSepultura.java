package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.*;

// Espacio físico dentro de un cementerio (sector, bloque y número). Su estado indica
// si está Disponible, Reservada para un sepelio u Ocupada.
@Getter
@Setter
@NoArgsConstructor
@Entity
// La base no permite repetir la misma ubicación (UNIQUE fide_unidades_sepultura_ubicacion_uq)
@Table(name = "fide_unidades_sepultura_tb")
public class UnidadSepultura implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad_sepultura")
    private Integer idUnidadSepultura;

    @ManyToOne
    @JoinColumn(name = "id_cementerio")
    private Cementerio cementerio;

    @ManyToOne
    @JoinColumn(name = "id_tipo_unidad")
    private TipoUnidad tipoUnidad;

    @Column(nullable = false, length = 100)
    @NotBlank
    @Size(max = 100)
    private String sector;

    @Column(nullable = false, length = 100)
    @NotBlank
    @Size(max = 100)
    private String bloque;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private Integer numero;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private Integer capacidad;

    // Disponible, Reservada u Ocupada
    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    // Texto corto para mostrar la ubicación en selects y listados
    public String getUbicacion() {
        return (cementerio != null ? cementerio.getNombreCementerio() : "")
                + " · " + sector + " · " + bloque + " · #" + numero;
    }
}
