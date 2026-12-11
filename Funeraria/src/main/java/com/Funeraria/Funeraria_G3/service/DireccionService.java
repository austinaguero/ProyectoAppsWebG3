package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Canton;
import com.Funeraria.Funeraria_G3.domain.Distrito;
import com.Funeraria.Funeraria_G3.domain.Provincia;
import com.Funeraria.Funeraria_G3.repository.CantonRepository;
import com.Funeraria.Funeraria_G3.repository.DistritoRepository;
import com.Funeraria.Funeraria_G3.repository.ProvinciaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Catálogos de provincia, cantón y distrito para los selects en cascada de la dirección.
// Se mandan completos a la vista y el filtrado se hace con JavaScript, así no hay que ir al servidor
// cada vez que se cambia la provincia.
@Service
@RequiredArgsConstructor
public class DireccionService {

    // Los repositorios son final para asegurar la inmutabilidad
    private final ProvinciaRepository provinciaRepository;
    private final CantonRepository cantonRepository;
    private final DistritoRepository distritoRepository;

    // Provincias en orden de código (1 San José ... 7 Limón)
    @Transactional(readOnly = true)
    public List<Provincia> getProvincias() {
        return provinciaRepository.findAllByOrderByIdProvinciaAsc();
    }

    // Todos los cantones; cada uno trae su provincia para poder filtrarlos
    @Transactional(readOnly = true)
    public List<Canton> getCantones() {
        return cantonRepository.findAllByOrderByIdCantonAsc();
    }

    // Todos los distritos; cada uno trae su cantón
    @Transactional(readOnly = true)
    public List<Distrito> getDistritos() {
        return distritoRepository.findAllByOrderByIdDistritoAsc();
    }

    // Los tres vienen y el distrito pertenece al cantón y el cantón a la provincia
    @Transactional(readOnly = true)
    public boolean isDireccionValida(Integer idProvincia, Integer idCanton, Integer idDistrito) {
        if (idProvincia == null || idCanton == null || idDistrito == null) {
            return false;
        }
        var distrito = distritoRepository.findById(idDistrito).orElse(null);
        return distrito != null
                && distrito.getCanton().getIdCanton().equals(idCanton)
                && distrito.getCanton().getProvincia().getIdProvincia().equals(idProvincia);
    }
}
