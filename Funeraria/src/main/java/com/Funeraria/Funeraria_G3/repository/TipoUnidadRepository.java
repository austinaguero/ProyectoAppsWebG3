package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.TipoUnidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Tipos de unidad de sepultura.
@Repository
public interface TipoUnidadRepository extends JpaRepository<TipoUnidad, Integer> {

    // Tipos activos para el formulario de unidades
    public List<TipoUnidad> findByEstadoNombreEstado(String nombreEstado);

}
