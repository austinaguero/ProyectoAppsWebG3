package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Fallecido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Fallecidos (HU-04).
@Repository
public interface FallecidoRepository extends JpaRepository<Fallecido, String> {

    // Fallecidos según estado; los activos son los que salen en el select del servicio
    public List<Fallecido> findByEstadoNombreEstado(String nombreEstado);

}
