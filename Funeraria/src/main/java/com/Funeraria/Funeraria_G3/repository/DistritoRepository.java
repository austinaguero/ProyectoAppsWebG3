package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Distrito;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Distritos para el select de la dirección.
@Repository
public interface DistritoRepository extends JpaRepository<Distrito, Integer> {

    // Todos los distritos; el navegador los filtra según el cantón escogido
    public List<Distrito> findAllByOrderByIdDistritoAsc();

}
