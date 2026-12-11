package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Financiamiento;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Contratos de planes de previsión. Aquí están las consultas más pesadas del módulo de
// pagos (estado de cuenta, morosos y reportes), todas en SQL nativo.
@Repository
public interface FinanciamientoRepository extends JpaRepository<Financiamiento, Integer> {

    // Listado de contratos, del más reciente al más antiguo
    public List<Financiamiento> findAllByOrderByIdFinanciamientoDesc();

    //Consulta SQL (HU-10) que recupera los contratos cuyo número es el texto buscado o cuya cédula
    //o nombre completo del cliente contiene el texto, y los ordena del más reciente al más antiguo
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_financiamientos_tb f JOIN fide_personas_tb p ON p.cedula = f.cedula_cliente "
            + "WHERE CAST(f.id_financiamiento AS CHAR) = :texto "
            + "OR f.cedula_cliente LIKE CONCAT('%', :texto, '%') "
            + "OR CONCAT_WS(' ', p.nombre, p.apellido_1, p.apellido_2) LIKE CONCAT('%', :texto, '%') "
            + "ORDER BY f.id_financiamiento DESC")
    public List<Financiamiento> consultaSQL(String texto);

    //Consulta SQL (HU-11) del estado de cuenta: recupera los contratos cuyo número es el texto buscado o cuya
    //cédula o nombre del cliente contiene el texto (vacío trae todos), filtrados por situación:
    //«pagado» (todas sus cuotas pagadas), «mora» (alguna cuota vencida sin pagar) o «alDia»; vacío trae todos.
    //La fecha de hoy llega de Java para usar la zona horaria de la aplicación y no la de la base
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_financiamientos_tb f JOIN fide_personas_tb p ON p.cedula = f.cedula_cliente "
            + "WHERE (:texto = '' OR CAST(f.id_financiamiento AS CHAR) = :texto "
            + "OR f.cedula_cliente LIKE CONCAT('%', :texto, '%') "
            + "OR CONCAT_WS(' ', p.nombre, p.apellido_1, p.apellido_2) LIKE CONCAT('%', :texto, '%')) "
            + "AND (:situacion = '' OR :situacion = CASE "
            + "WHEN NOT EXISTS (SELECT 1 FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = f.id_financiamiento AND e.nombre_estado <> 'Pagada') THEN 'pagado' "
            + "WHEN EXISTS (SELECT 1 FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = f.id_financiamiento AND e.nombre_estado <> 'Pagada' "
            + "AND q.fecha_vencimiento < :hoy) THEN 'mora' "
            + "ELSE 'alDia' END) "
            + "ORDER BY f.id_financiamiento DESC")
    public List<Financiamiento> consultaSQLEstadoCuenta(String texto, String situacion, LocalDate hoy);

    //Consulta SQL (HU-13) que recupera los contratos con al menos una cuota sin pagar que venció hace más de
    //:dias días calendario (vencimiento anterior a :limite = hoy menos los días), ordenados de la mora más antigua
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_financiamientos_tb f "
            + "WHERE EXISTS (SELECT 1 FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = f.id_financiamiento AND e.nombre_estado <> 'Pagada' "
            + "AND q.fecha_vencimiento < :limite) "
            + "ORDER BY (SELECT MIN(q2.fecha_vencimiento) FROM fide_cuotas_tb q2 "
            + "JOIN fide_estado_tb e2 ON e2.id_estado = q2.id_estado "
            + "WHERE q2.id_financiamiento = f.id_financiamiento AND e2.nombre_estado <> 'Pagada') ASC")
    public List<Financiamiento> consultaSQLMorosos(LocalDate limite);

    //Consulta SQL (HU-19 reporte de financiamientos en mora) que recupera los contratos con al menos una cuota
    //sin pagar que venció dentro del rango de fechas (antes de hoy)
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_financiamientos_tb f "
            + "WHERE EXISTS (SELECT 1 FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = f.id_financiamiento AND e.nombre_estado <> 'Pagada' "
            + "AND q.fecha_vencimiento BETWEEN :desde AND :hasta AND q.fecha_vencimiento < :hoy) "
            + "ORDER BY f.id_financiamiento ASC")
    public List<Financiamiento> consultaSQLMoraPeriodo(LocalDate desde, LocalDate hasta, LocalDate hoy);

    //Consulta SQL (HU-19 reporte de planes activos) que recupera los contratos activos (sin cancelar)
    //que iniciaron dentro del rango de fechas
    @Query(nativeQuery = true,
            value = "SELECT f.* FROM fide_financiamientos_tb f JOIN fide_estado_tb e ON e.id_estado = f.id_estado "
            + "WHERE e.nombre_estado = 'Activo' AND f.fecha_inicio BETWEEN :desde AND :hasta "
            + "ORDER BY f.fecha_inicio ASC, f.id_financiamiento ASC")
    public List<Financiamiento> consultaSQLPlanesActivos(LocalDate desde, LocalDate hasta);
}
