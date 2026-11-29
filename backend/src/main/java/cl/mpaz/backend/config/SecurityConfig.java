package cl.mpaz.backend.config;

import cl.mpaz.backend.repository.UsuarioRepository;
import cl.mpaz.backend.security.TokenService;
import cl.mpaz.backend.security.TokenAuthenticationFilter;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ==========================================
    // AUTENTICACION DE USUARIOS DESDE MYSQL
    // ==========================================

    @Bean
    public UserDetailsService userDetailsService(
            UsuarioRepository repository) {

        return username -> repository.findByUsername(username)
                .map(usuario -> User
                        .withUsername(usuario.getUsername())
                        .password(usuario.getClave())
                        .roles(usuario.getRol())
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado"));
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    // ==========================================
    // SEGURIDAD API REST - BEARER TOKEN
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            TokenService tokenService,
            UserDetailsService userDetailsService)
            throws Exception {

        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**"))

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .requestCache(cache -> cache.disable())

                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())

                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED)))

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR).permitAll()

                        // Inicio de sesion publico
                        .requestMatchers(
                                HttpMethod.POST, "/api/auth/login")
                        .permitAll()

                        // Consultar usuario autenticado
                        .requestMatchers(
                                HttpMethod.GET, "/api/auth/me")
                        .authenticated()

                        // Cierre de sesion
                        .requestMatchers(
                                HttpMethod.POST, "/api/auth/logout")
                        .authenticated()

                        // Permisos por perfil
                        .requestMatchers("/api/estudiante/**")
                        .hasRole("ESTUDIANTE")

                        .requestMatchers("/api/docente/**")
                        .hasRole("DOCENTE")

                        .requestMatchers("/api/utp/**")
                        .hasRole("UTP")

                        // Denegar cualquier otra ruta
                        .anyRequest().denyAll())

                .addFilterBefore(
                        new TokenAuthenticationFilter(
                                tokenService, userDetailsService),
                        AnonymousAuthenticationFilter.class);

        return http.build();
    }
}