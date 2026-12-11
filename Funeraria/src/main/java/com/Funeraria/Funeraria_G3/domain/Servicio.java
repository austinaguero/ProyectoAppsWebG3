package com.Funeraria.Funeraria_G3.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

// Servicio funerario contratado para un fallecido (velación, sepelio, cremación).
// En la HU-15 se le agregan los productos que consume.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fide_servicios_tb")
public class Servicio implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio")
    private Integer idServicio;

    // Relación con el fallecido asociado al servicio (HU-05)
    @ManyToOne
    @JoinColumn(name = "cedula_fallecido")
    private Fallecido fallecido;

    @ManyToOne
    @JoinColumn(name = "id_tipo_servicio")
    private TipoServicio tipoServicio;

    @Column(length = 200)
    @Size(max = 200)
    private String descripcion;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaSolicitud;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    // HU-15: relación de uno a muchos con los productos e insumos que requiere el servicio
    // Sin "cascade" ni "orphanRemoval" para evitar la propagación de operaciones.
    @OneToMany(mappedBy = "servicio")
    private List<ServicioProducto> productos;
}
