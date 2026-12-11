package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Canton;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Cantones para el select de la dirección.
@Repository
public interface CantonRepository extends JpaRepository<Canton, Integer> {

    // Todos los cantones en orden de código; el filtro por provincia se hace en el navegador
    public List<Canton> findAllByOrderByIdCantonAsc();

}
