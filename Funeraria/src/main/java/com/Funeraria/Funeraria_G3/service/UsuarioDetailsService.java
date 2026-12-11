package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Rol;
import com.Funeraria.Funeraria_G3.domain.Usuario;
import com.Funeraria.Funeraria_G3.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-20: carga el usuario que inicia sesión y sus roles (igual que UsuarioDetailsService en Tienda)
@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    //Este método busca el registro con el usuario pasado (del login) en fide_usuarios_tb.
    //Solo encuentra usuarios «Activo»: un usuario desactivado o pendiente no puede iniciar sesión (HU-20 criterio 2).
    //Si lo encuentra guarda su nombre en la sesión (para el menú) y genera los roles del usuario.
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //Se busca el usuario activo con ese nombre de usuario
        Usuario usuario = usuarioRepository.findByUsuarioAndEstadoNombreEstado(username, "Activo")
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        //Si estamos acá... se encontró el usuario, guardamos su nombre para mostrarlo en el menú
        session.removeAttribute("nombreUsuario");
        session.setAttribute("nombreUsuario", usuario.getPersona().getNombreCompleto());
        // Y su foto (Firebase), igual que imagenUsuario en Tienda; si no tiene, el menú muestra un ícono
        session.removeAttribute("imagenUsuario");
        session.setAttribute("imagenUsuario", usuario.getRutaImagen());

        //Se cargan los roles del usuario y se generan como roles de seguridad...
        Set<GrantedAuthority> roles = new HashSet<>();
        for (Rol rol : usuario.getRoles()) {
            roles.add(new SimpleGrantedAuthority("ROLE_" + rol.getNombreRol()));
        }

        //Se retorna el usuario con la información de él
        return new User(usuario.getUsuario(), usuario.getContrasena(), roles);
    }
}
