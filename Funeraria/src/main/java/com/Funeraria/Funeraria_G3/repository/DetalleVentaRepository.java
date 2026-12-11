package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Líneas de las ventas (HU-17). Con lo que trae JpaRepository basta: se guardan y se leen
// desde la venta (venta.getDetalles()).
@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {

}
