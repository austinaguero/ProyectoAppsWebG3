package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Correo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Correos de contacto (fide_correo_tb).
@Repository
public interface CorreoRepository extends JpaRepository<Correo, String> {

    // Correos de contacto de una persona
    public List<Correo> findByPersonaCedula(String cedula);
}
