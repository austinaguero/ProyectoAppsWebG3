package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Ruta;
import com.Funeraria.Funeraria_G3.repository.RutaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-20: rutas del sistema y el rol que exige cada una (igual que RutaService en Tienda)
@Service
@RequiredArgsConstructor
public class RutaService {

    // El repositorio es final para asegurar la inmutabilidad
    private final RutaRepository rutaRepository;

    // Solo las rutas activas; desactivar una ruta en la tabla la deja sin protección al reiniciar
    @Transactional(readOnly = true)
    public List<Ruta> getRutas() {
        return rutaRepository.findByEstadoNombreEstadoOrderByRequiereRolAsc("Activo");
    }
}
