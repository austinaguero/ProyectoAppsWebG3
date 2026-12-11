package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Pago;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Pagos de cuotas (HU-12).
@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    //Consulta SQL (HU-19 reporte de ingresos) que recupera los pagos de cuotas registrados en el rango de fechas
    @Query(nativeQuery = true,
            value = "SELECT p.* FROM fide_pagos_tb p JOIN fide_estado_tb e ON e.id_estado = p.id_estado "
            + "WHERE e.nombre_estado = 'Activo' AND p.fecha_pago BETWEEN :desde AND :hasta "
            + "ORDER BY p.fecha_pago ASC, p.id_pago ASC")
    public List<Pago> consultaSQLIngresos(LocalDate desde, LocalDate hasta);
}
