package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Bitácora de entradas y salidas del inventario (HU-14 y HU-15).
@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {

    // Historial de movimientos, del más reciente al más antiguo
    public List<MovimientoInventario> findAllByOrderByFechaMovimientoDescIdMovimientoDesc();
}
