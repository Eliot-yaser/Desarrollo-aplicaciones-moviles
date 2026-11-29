package cl.mpaz.backend.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    private static final long DURACION_SEGUNDOS = 7200;

    private final SecureRandom random = new SecureRandom();

    private final Map<String, Sesion> sesiones =
            new ConcurrentHashMap<>();

    private record Sesion(
            String username,
            Instant expiracion
    ) {}

    public String generarToken(String username) {

        Instant ahora = Instant.now();

        sesiones.entrySet().removeIf(entry ->
                !entry.getValue().expiracion().isAfter(ahora));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        sesiones.put(
                token,
                new Sesion(
                        username,
                        ahora.plusSeconds(DURACION_SEGUNDOS)
                )
        );

        return token;
    }

    public Optional<String> validarToken(String token) {

        Sesion sesion = sesiones.get(token);

        if (sesion == null) {
            return Optional.empty();
        }

        if (!sesion.expiracion().isAfter(Instant.now())) {
            sesiones.remove(token);
            return Optional.empty();
        }

        return Optional.of(sesion.username());
    }

    public void eliminarToken(String token) {
        sesiones.remove(token);
    }
}