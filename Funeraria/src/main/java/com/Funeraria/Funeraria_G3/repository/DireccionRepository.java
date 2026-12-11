package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Domicilios de las personas; solo se usan save y findById de JpaRepository.
@Repository
public interface DireccionRepository extends JpaRepository<Direccion, String> {

}
