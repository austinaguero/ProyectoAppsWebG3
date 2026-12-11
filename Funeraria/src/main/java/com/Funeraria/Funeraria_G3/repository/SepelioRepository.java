package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Sepelio;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Sepelios programados (HU-06, HU-07 y HU-09).
@Repository
public interface SepelioRepository extends JpaRepository<Sepelio, Integer> {

    // Agenda completa, del sepelio más próximo al más lejano
    public List<Sepelio> findAllByOrderByHoraSepelioAsc();

    // Un servicio solo puede tener un sepelio
    public boolean existsByServicioIdServicio(Integer idServicio);

    // Para no borrar ni reasignar una unidad que ya está reservada en un sepelio
    public boolean existsByUnidadSepulturaIdUnidadSepultura(Integer idUnidadSepultura);

    //Consulta SQL (HU-07) que recupera los sepelios del responsable que empiezan dentro del rango
    //(inicio, fin), sin contar el sepelio que se está editando, ordenados por hora
    @Query(nativeQuery = true,
            value = "SELECT s.* FROM fide_sepelios_tb s "
            + "WHERE s.cedula_responsable = :cedulaResponsable "
            + "AND s.hora_sepelio > :inicio AND s.hora_sepelio < :fin "
            + "AND s.id_sepelio <> :idSepelio "
            + "ORDER BY s.hora_sepelio ASC")
    public List<Sepelio> consultaSQL(String cedulaResponsable, LocalDateTime inicio, LocalDateTime fin, Integer idSepelio);

    //Consulta SQL (HU-19 reporte de ocupación) que recupera los sepelios con unidad de sepultura asignada
    //programados dentro del rango de fechas
    @Query(nativeQuery = true,
            value = "SELECT s.* FROM fide_sepelios_tb s "
            + "WHERE s.id_unidad_sepultura IS NOT NULL AND s.fecha_sepelio BETWEEN :desde AND :hasta "
            + "ORDER BY s.fecha_sepelio ASC")
    public List<Sepelio> consultaSQLPeriodo(LocalDate desde, LocalDate hasta);
}
