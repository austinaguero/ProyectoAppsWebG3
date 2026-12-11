package com.Funeraria.Funeraria_G3;

import com.Funeraria.Funeraria_G3.domain.Ruta;
import com.Funeraria.Funeraria_G3.service.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// HU-20: seguridad igual que SecurityConfig en Tienda: las rutas y el rol que exige cada una salen de
// fide_rutas_tb (según el rol de cada historia de usuario) y los usuarios de fide_usuarios_tb
@Configuration
public class SecurityConfig {

    //Este método es quien genera el proceso de autorización...
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, @Lazy RutaService rutaService)
            throws Exception {

        // Las rutas se leen una sola vez al arrancar: si se cambia fide_rutas_tb hay que reiniciar la app
        var rutas = rutaService.getRutas();

        http.authorizeHttpRequests(requests -> {
            for (Ruta ruta : rutas) {
                if (ruta.isRequiereRol()) {
                    // hasRole le agrega el prefijo ROLE_, igual que las authorities que arma UsuarioDetailsService
                    requests.requestMatchers(ruta.getRuta()).hasRole(ruta.getRol().getNombreRol());
                } else {
                    requests.requestMatchers(ruta.getRuta()).permitAll();
                }
            }
            // El resto (como la página principal) solo pide haber iniciado sesión
            requests.anyRequest().authenticated();
        });
        http.formLogin(form -> form // Configuración de formulario de login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/principal", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout // Configuración de logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions // Manejo de excepciones
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session // Configuración de sesiones
                // Una sesión por usuario; si entra desde otro lado, la sesión vieja se cierra en vez de bloquear el login
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );
        return http.build();
    }

    // Las contraseñas se guardan con BCrypt; por eso en la base se ven como $2a$10$...
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Conecta el login con nuestros usuarios (UsuarioDetailsService) y con BCrypt para comparar la clave
    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService) throws Exception {
        build.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}
