package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Rol;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Roles de seguridad (HU-20).
@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {

    // Un rol por nombre, útil para asignar roles sin depender del id
    public Optional<Rol> findByNombreRol(String nombreRol);

    // Todos los roles, para los checkboxes del usuario y la pantalla de permisos
    public List<Rol> findAllByOrderByIdRolAsc();
}
