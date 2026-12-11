package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.ServicioProducto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Productos que consume cada servicio (HU-15).
@Repository
public interface ServicioProductoRepository extends JpaRepository<ServicioProducto, Integer> {

    // Productos que requiere un servicio, ordenados por nombre
    public List<ServicioProducto> findByServicioIdServicioOrderByProductoNombreProductoAsc(Integer idServicio);

    // Un producto ya agregado a la lista del servicio (se suma la cantidad en lugar de repetirlo)
    public Optional<ServicioProducto> findByServicioIdServicioAndProductoIdProducto(Integer idServicio, Integer idProducto);
}
