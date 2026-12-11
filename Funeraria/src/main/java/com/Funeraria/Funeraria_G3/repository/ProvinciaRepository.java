package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Provincia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Provincias para el select de la dirección.
@Repository
public interface ProvinciaRepository extends JpaRepository<Provincia, Integer> {

    // Las 7 provincias en orden de código
    public List<Provincia> findAllByOrderByIdProvinciaAsc();

}
