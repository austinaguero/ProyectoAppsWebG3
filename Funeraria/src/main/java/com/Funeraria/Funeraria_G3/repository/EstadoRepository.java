package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Estado;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Catálogo de estados.
@Repository
public interface EstadoRepository extends JpaRepository<Estado, Integer> {

    // Se usa en casi todos los servicios para no amarrar el código a los ids de la tabla
    public Optional<Estado> findByNombreEstado(String nombreEstado);

    // Varios estados a la vez, por ejemplo los que se ofrecen en un select
    public List<Estado> findByNombreEstadoInOrderByIdEstado(List<String> nombres);

}
