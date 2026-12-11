package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Venta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Ventas de productos (HU-17).
@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    // Historial de ventas, de la más reciente a la más antigua
    public List<Venta> findAllByOrderByIdVentaDesc();

    //Consulta SQL (HU-17) que recupera las ventas cuyo número es el texto buscado o cuya cédula o nombre
    //del cliente contiene el texto (historial de compras del cliente), de la más reciente a la más antigua
    @Query(nativeQuery = true,
            value = "SELECT v.* FROM fide_ventas_tb v JOIN fide_personas_tb p ON p.cedula = v.cedula_cliente "
            + "WHERE CAST(v.id_venta AS CHAR) = :texto "
            + "OR v.cedula_cliente LIKE CONCAT('%', :texto, '%') "
            + "OR CONCAT_WS(' ', p.nombre, p.apellido_1, p.apellido_2) LIKE CONCAT('%', :texto, '%') "
            + "ORDER BY v.id_venta DESC")
    public List<Venta> consultaSQL(String texto);
}
