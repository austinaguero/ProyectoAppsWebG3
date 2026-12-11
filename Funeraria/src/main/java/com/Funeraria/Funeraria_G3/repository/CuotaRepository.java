package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Cuota;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Cuotas de los contratos. Todo lo que depende de la fecha recibe «hoy» desde Java:
// la base en Aiven está en UTC y daba un día de diferencia en la noche.
@Repository
public interface CuotaRepository extends JpaRepository<Cuota, Integer> {

    //Consulta SQL (HU-12 regla de prelación) que recupera las cuotas anteriores del mismo contrato
    //que están vencidas y sin pagar (la fecha de hoy llega de Java para usar la zona horaria de la aplicación)
    @Query(nativeQuery = true,
            value = "SELECT q.* FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = :idFinanciamiento AND q.numero_cuota < :numeroCuota "
            + "AND e.nombre_estado <> 'Pagada' AND q.fecha_vencimiento < :hoy "
            + "ORDER BY q.numero_cuota ASC")
    public List<Cuota> consultaSQLMora(Integer idFinanciamiento, Integer numeroCuota, LocalDate hoy);

    //Consulta SQL (HU-11 criterio 2) que recupera las cuotas del plan de pagos de un contrato filtradas por estado:
    //«pagado» (cuota Pagada), «mora» (vencida y sin pagar) o «alDia» (sin pagar y sin vencer); vacío trae todas.
    //La fecha de hoy llega de Java para usar la zona horaria de la aplicación
    @Query(nativeQuery = true,
            value = "SELECT q.* FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = :idFinanciamiento "
            + "AND (:estadoCuota = '' OR :estadoCuota = CASE WHEN e.nombre_estado = 'Pagada' THEN 'pagado' "
            + "WHEN q.fecha_vencimiento < :hoy THEN 'mora' ELSE 'alDia' END) "
            + "ORDER BY q.numero_cuota ASC")
    public List<Cuota> consultaSQLPlanPagos(Integer idFinanciamiento, String estadoCuota, LocalDate hoy);

    //Consulta SQL (HU-12 pago de varias cuotas) que recupera las cuotas sin pagar de un contrato a partir
    //de un número de cuota, ordenadas por número (las que se pagan juntas, en orden)
    @Query(nativeQuery = true,
            value = "SELECT q.* FROM fide_cuotas_tb q JOIN fide_estado_tb e ON e.id_estado = q.id_estado "
            + "WHERE q.id_financiamiento = :idFinanciamiento AND q.numero_cuota >= :numeroCuota "
            + "AND e.nombre_estado <> 'Pagada' "
            + "ORDER BY q.numero_cuota ASC")
    public List<Cuota> consultaSQLPendientes(Integer idFinanciamiento, Integer numeroCuota);
}
