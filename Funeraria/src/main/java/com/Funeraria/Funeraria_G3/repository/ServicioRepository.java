package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Servicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Servicios funerarios.
@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Integer> {

    // Servicios según su estado (Pendiente, En Ejecución, Completado...)
    public List<Servicio> findByEstadoNombreEstado(String nombreEstado);

}
