package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Constante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Constantes del sistema (HU-20).
@Repository
public interface ConstanteRepository extends JpaRepository<Constante, Integer> {

    // Una constante por su nombre, por ejemplo «pago.recargo.porcentaje»
    public Optional<Constante> findByAtributo(String atributo);

    // Listado del mantenimiento, en orden alfabético
    public List<Constante> findAllByOrderByAtributoAsc();
}
