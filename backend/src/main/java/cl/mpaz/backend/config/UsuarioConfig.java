package cl.mpaz.backend.config;

import cl.mpaz.backend.entity.Usuario;
import cl.mpaz.backend.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsuarioConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CommandLineRunner inicializarUsuarios(
            UsuarioRepository repository,
            PasswordEncoder encoder,
            @Value("${MPAZ_DEMO_PASSWORD:}") String claveDemo) {

        return args -> {

            if (claveDemo.isBlank()) {
                return;
            }

            crearUsuario(repository, encoder,
                    "Estudiante", "estudiante1",
                    claveDemo, "ESTUDIANTE");

            crearUsuario(repository, encoder,
                    "Docente", "docente1",
                    claveDemo, "DOCENTE");

            crearUsuario(repository, encoder,
                    "Jefe UTP", "utp1",
                    claveDemo, "UTP");
        };
    }

    private void crearUsuario(
            UsuarioRepository repository,
            PasswordEncoder encoder,
            String nombre,
            String username,
            String clave,
            String rol) {

        if (!repository.existsByUsername(username)) {

            Usuario usuario = new Usuario(
                    nombre,
                    username,
                    encoder.encode(clave),
                    rol
            );

            repository.save(usuario);

            System.out.println("Usuario creado: " + username);
        }
    }
}