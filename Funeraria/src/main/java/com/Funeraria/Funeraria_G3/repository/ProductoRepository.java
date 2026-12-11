package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Catálogo de productos e insumos del inventario.
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Productos del catálogo ordenados por nombre
    public List<Producto> findAllByOrderByNombreProductoAsc();

    // Productos según su estado (select de la entrada de inventario)
    public List<Producto> findByEstadoNombreEstadoOrderByNombreProductoAsc(String nombreEstado);
}
