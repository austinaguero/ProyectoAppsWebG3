package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Ruta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Rutas protegidas que lee SecurityConfig al arrancar.
@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    // Primero las rutas públicas y luego las que exigen un rol (como en Tienda)
    public List<Ruta> findByEstadoNombreEstadoOrderByRequiereRolAsc(String nombreEstado);
}
