package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Cementerio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Cementerios para los filtros de unidades y el mantenimiento.
@Repository
public interface CementerioRepository extends JpaRepository<Cementerio, Integer> {

    // Cementerios en un estado (normalmente «Activo»), por nombre
    public List<Cementerio> findByEstadoNombreEstadoOrderByNombreCementerioAsc(String nombreEstado);

}
