package com.Funeraria.Funeraria_G3.repository;

import com.Funeraria.Funeraria_G3.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// Usuarios del sistema (HU-20) y responsables de sepelios, servicios e inventario.
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    // Usuarios activos de un rol (responsables de sepelios, vendedores, ...)
    public List<Usuario> findByRolesNombreRolAndEstadoNombreEstado(String nombreRol, String nombreEstado);

    // Inicio de sesión: solo los usuarios en el estado indicado («Activo»)
    public Optional<Usuario> findByUsuarioAndEstadoNombreEstado(String usuario, String nombreEstado);

    // Por nombre de usuario sin importar el estado (validar que no se repita)
    public Optional<Usuario> findByUsuario(String usuario);

    // Activación desde el enlace del correo: usuario, clave temporal y estado «Pendiente»
    public Optional<Usuario> findByUsuarioAndContrasenaAndEstadoNombreEstado(String usuario, String contrasena,
            String nombreEstado);

    // Listado del mantenimiento de usuarios
    public List<Usuario> findAllByOrderByUsuarioAsc();

    //Consulta SQL (HU-20 recordar contraseña) que recupera el usuario con ese nombre de usuario o cuyo
    //correo de contacto es el indicado
    @Query(nativeQuery = true,
            value = "SELECT u.* FROM fide_usuarios_tb u "
            + "WHERE u.usuario = :usuario OR u.cedula_usuario IN "
            + "(SELECT c.cedula FROM fide_correo_tb c WHERE c.nombre_correo = :correo) "
            + "LIMIT 1")
    public Optional<Usuario> consultaSQLUsuarioOCorreo(String usuario, String correo);
}
