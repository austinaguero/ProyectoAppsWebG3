package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Correo;
import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.Persona;
import com.Funeraria.Funeraria_G3.domain.Rol;
import com.Funeraria.Funeraria_G3.domain.Usuario;
import com.Funeraria.Funeraria_G3.repository.CorreoRepository;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.PersonaRepository;
import com.Funeraria.Funeraria_G3.repository.RolRepository;
import com.Funeraria.Funeraria_G3.repository.UsuarioRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// HU-20: usuarios del sistema y sus roles (igual que UsuarioService en Tienda)
@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String ACTIVO = "Activo";
    private static final String INACTIVO = "Inactivo";
    private static final String PENDIENTE = "Pendiente";

    // Los repositorios son final para asegurar la inmutabilidad
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PersonaRepository personaRepository;
    private final CorreoRepository correoRepository;
    private final EstadoRepository estadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final FirebaseStorageService firebaseStorageService;

    // Colaboradores que pueden ser responsables de un sepelio
    @Transactional(readOnly = true)
    public List<Usuario> getColaboradores() {
        return usuarioRepository.findByRolesNombreRolAndEstadoNombreEstado("Personal operativo", ACTIVO);
    }

    // HU-17: vendedores que pueden registrar una venta de productos
    @Transactional(readOnly = true)
    public List<Usuario> getVendedores() {
        return usuarioRepository.findByRolesNombreRolAndEstadoNombreEstado("Encargado de ventas", ACTIVO);
    }

    // Todos los usuarios para el mantenimiento (HU-20)
    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByUsuarioAsc();
    }

    // Usuario por cédula, que es la llave de la tabla
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(String cedulaUsuario) {
        return usuarioRepository.findById(cedulaUsuario);
    }

    // Usuario por su nombre de usuario (el que se escribe en el login)
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsuario(String usuario) {
        return usuarioRepository.findByUsuario(usuario);
    }

    // Para el registro: si ya hay alguien con ese usuario o ese correo no se deja crear otro
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsuarioOCorreo(String usuario, String correo) {
        return usuarioRepository.consultaSQLUsuarioOCorreo(usuario == null ? "" : usuario.trim(),
                correo == null ? "" : correo.trim());
    }

    // Usuario «Pendiente» con esa clave temporal (enlace de activación del correo)
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPendiente(String usuario, String clave) {
        return usuarioRepository.findByUsuarioAndContrasenaAndEstadoNombreEstado(usuario, clave, PENDIENTE);
    }

    // Usuario que inició sesión (responsable de las entradas, los cambios de estado y las ventas)
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return Optional.empty();
        }
        return usuarioRepository.findByUsuario(auth.getName());
    }

    // Roles para los checkboxes del formulario y la pantalla de permisos
    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAllByOrderByIdRolAsc();
    }

    // HU-20 criterio 1: crea o modifica un usuario con sus datos personales, correo, nombre de usuario, contraseña
    // y roles. Un usuario nuevo queda «Activo». Al modificar, si no se escribe contraseña se conserva la actual.
    // El controlador ya validó que el nombre de usuario no esté repetido.
    @Transactional
    public boolean save(Usuario usuario, String nombre, String apellido1, String apellido2, String correo,
            List<Integer> idRoles, boolean nuevo, MultipartFile imagenFile) {
        String cedula = usuario.getCedulaUsuario().trim();
        guardarPersona(cedula, nombre, apellido1, apellido2, true);
        guardarCorreo(cedula, correo);

        Usuario registro;
        if (nuevo) {
            if (usuario.getContrasena() == null || usuario.getContrasena().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria para un usuario nuevo.");
            }
            registro = new Usuario();
            registro.setCedulaUsuario(cedula);
            registro.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
            registro.setFechaCreacion(LocalDate.now());
            registro.setEstado(getEstado(ACTIVO));
        } else {
            registro = usuarioRepository.findById(cedula)
                    .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
            if (usuario.getContrasena() != null && !usuario.getContrasena().isBlank()) {
                registro.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
            }
        }
        registro.setUsuario(usuario.getUsuario().trim());
        registro.setRoles(new HashSet<>(rolRepository.findAllById(idRoles)));
        // Si no se escoge otra foto, la que tenía se conserva (registro viene de la base al editar)
        usuarioRepository.save(registro);
        return subirImagen(registro, imagenFile);
    }

    // HU-20 criterio 2: desactiva un usuario activo (eliminación lógica: no puede iniciar sesión y se conserva el
    // historial de sus operaciones) o vuelve a activar uno inactivo
    @Transactional
    public void cambiarEstado(String cedulaUsuario) {
        var usuario = usuarioRepository.findById(cedulaUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
        usuario.setEstado(getEstado(ACTIVO.equals(usuario.getEstado().getNombreEstado()) ? INACTIVO : ACTIVO));
        usuarioRepository.save(usuario);
    }

    // --- Sección para gestionar los roles de un usuario (pantalla de permisos, como usuario_rol en Tienda) ---
    @Transactional
    public void asignarRol(String usuario, Integer idRol) {
        var registro = usuarioRepository.findByUsuario(usuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuario));
        var rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado."));
        registro.getRoles().add(rol);
        usuarioRepository.save(registro);
    }

    // Le quita un rol al usuario. Como la relación es @ManyToMany, basta con sacarlo de la lista y guardar
    @Transactional
    public void eliminarRol(String usuario, Integer idRol) {
        var registro = usuarioRepository.findByUsuario(usuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuario));
        registro.getRoles().removeIf(rol -> rol.getIdRol().equals(idRol));
        usuarioRepository.save(registro);
    }

    // --- Registro con activación por correo (como RegistroService en Tienda) ---

    // Crea el usuario «Pendiente» con una clave temporal y sin roles; el administrador le asigna los roles
    @Transactional
    public void crearPendiente(Usuario usuario, String nombre, String apellido1, String apellido2, String correo,
            String clave) {
        String cedula = usuario.getCedulaUsuario().trim();
        guardarPersona(cedula, nombre, apellido1, apellido2, false);
        guardarCorreo(cedula, correo);
        Usuario registro = new Usuario();
        registro.setCedulaUsuario(cedula);
        registro.setUsuario(usuario.getUsuario().trim());
        registro.setContrasena(clave);
        registro.setFechaCreacion(LocalDate.now());
        registro.setEstado(getEstado(PENDIENTE));
        usuarioRepository.save(registro);
    }

    // «Recordar contraseña»: un usuario activo queda «Pendiente» con una clave temporal nueva
    @Transactional
    public void ponerPendiente(Usuario usuario, String clave) {
        usuario.setContrasena(clave);
        usuario.setEstado(getEstado(PENDIENTE));
        usuarioRepository.save(usuario);
    }

    // Activación desde el enlace del correo: guarda la contraseña escogida (con BCrypt) y deja el usuario «Activo»
    @Transactional
    public boolean activar(String usuario, String clave, String contrasena, MultipartFile imagenFile) {
        var registro = getUsuarioPendiente(usuario, clave)
                .orElseThrow(() -> new IllegalArgumentException("El enlace de activación no es válido."));
        registro.setContrasena(passwordEncoder.encode(contrasena));
        registro.setEstado(getEstado(ACTIVO));
        usuarioRepository.save(registro);
        // Como en Tienda, al activar la cuenta la persona puede subir su foto (es opcional)
        return subirImagen(registro, imagenFile);
    }

    // Sube la foto a Firebase (carpeta usuario, archivo img + cédula) y guarda la URL. Devuelve false si
    // Firebase falla: el usuario ya quedó guardado y solo se avisa que la foto no subió (igual que el producto).
    private boolean subirImagen(Usuario registro, MultipartFile imagenFile) {
        if (imagenFile == null || imagenFile.isEmpty()) {
            return true;
        }
        try {
            registro.setRutaImagen(firebaseStorageService.uploadImage(imagenFile, "usuario", registro.getCedulaUsuario()));
            usuarioRepository.save(registro);
            return true;
        } catch (IOException e) {
            log.warn("No fue posible almacenar la foto del usuario {}", registro.getUsuario(), e);
            return false;
        }
    }

    // Guarda (o actualiza) los datos personales; si la persona ya existe y no se pide actualizar, se conservan
    private void guardarPersona(String cedula, String nombre, String apellido1, String apellido2, boolean actualizar) {
        Persona persona = personaRepository.findById(cedula).orElse(null);
        if (persona == null) {
            persona = new Persona();
            persona.setCedula(cedula);
            persona.setEstado(getEstado(ACTIVO));
        } else if (!actualizar) {
            return;
        }
        persona.setNombre(nombre.trim());
        persona.setApellido1(apellido1.trim());
        persona.setApellido2(apellido2 == null ? null : apellido2.trim());
        personaRepository.save(persona);
    }

    // Agrega el correo de contacto de la persona si todavía no lo tiene
    private void guardarCorreo(String cedula, String correo) {
        if (correo == null || correo.isBlank() || correoRepository.existsById(correo.trim())) {
            return;
        }
        Correo registro = new Correo();
        registro.setNombreCorreo(correo.trim());
        registro.setPersona(personaRepository.findById(cedula).orElseThrow());
        registro.setEstado(getEstado(ACTIVO));
        correoRepository.save(registro);
    }

    // Activo, Inactivo o Pendiente
    private Estado getEstado(String nombre) {
        return estadoRepository.findByNombreEstado(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el estado " + nombre + "."));
    }
}
