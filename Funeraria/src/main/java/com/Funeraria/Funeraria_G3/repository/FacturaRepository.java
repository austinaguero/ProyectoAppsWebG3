package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Factura;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Facturas de las ventas (HU-17 y HU-18).
@Repository
public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    //Consulta SQL (HU-19 reporte de ingresos) que recupera las facturas no anuladas emitidas en el rango de fechas
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_facturacion_tb f JOIN fide_estado_tb e ON e.id_estado = f.id_estado "
            + "WHERE e.nombre_estado <> 'Anulada' AND f.fecha_emision BETWEEN :desde AND :hasta "
            + "ORDER BY f.fecha_emision ASC, f.id_factura ASC")
    public List<Factura> consultaSQLIngresos(LocalDate desde, LocalDate hasta);
}
