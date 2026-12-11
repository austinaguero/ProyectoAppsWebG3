package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.AlertaStock;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Acceso a las alertas de stock mínimo (HU-16).
@Repository
public interface AlertaStockRepository extends JpaRepository<AlertaStock, Integer> {

    // Alertas según su estado («Activo»: productos que siguen por debajo del mínimo)
    public List<AlertaStock> findByEstadoNombreEstadoOrderByFechaAlertaDesc(String nombreEstado);

    // Alerta de un producto en un estado (un producto tiene a lo sumo una alerta activa)
    public Optional<AlertaStock> findFirstByProductoIdProductoAndEstadoNombreEstado(Integer idProducto, String nombreEstado);

    // Historial de alertas, de la más reciente a la más antigua
    public List<AlertaStock> findAllByOrderByFechaAlertaDescIdAlertaDesc();
}
