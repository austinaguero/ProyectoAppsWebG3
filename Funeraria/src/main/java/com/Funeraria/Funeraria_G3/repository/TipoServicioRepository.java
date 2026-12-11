package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.TipoServicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Tipos de servicio.
@Repository
public interface TipoServicioRepository extends JpaRepository<TipoServicio, Integer> {

    // Solo los tipos activos aparecen en el formulario del servicio
    public List<TipoServicio> findByEstadoNombreEstado(String nombreEstado);

}
