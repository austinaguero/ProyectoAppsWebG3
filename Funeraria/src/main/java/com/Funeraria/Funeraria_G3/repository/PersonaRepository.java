/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Personas. No necesita métodos extra: se busca y guarda por cédula con JpaRepository.
@Repository
public interface PersonaRepository extends JpaRepository<Persona, String> {

}
