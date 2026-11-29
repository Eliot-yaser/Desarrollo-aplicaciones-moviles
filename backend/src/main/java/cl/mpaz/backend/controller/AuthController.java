package cl.mpaz.backend.controller;

import cl.mpaz.backend.entity.Usuario;
import cl.mpaz.backend.repository.UsuarioRepository;
import cl.mpaz.backend.security.TokenService;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(
            UsuarioRepository usuarioRepository,
            AuthenticationManager authenticationManager,
            TokenService tokenService) {

        this.usuarioRepository = usuarioRepository;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    public record LoginRequest(
            String username,
            String clave
    ) {}

    // NUEVO INICIO DE SESION CON TOKEN
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestBody LoginRequest request) {

        if (request.username() == null
                || request.clave() == null
                || request.username().isBlank()
                || request.clave().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Usuario y contrasena obligatorios");
        }

        String username = request.username().trim();

        try {

            var autenticacion = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            request.clave()
                    )
            );

            username = autenticacion.getName();

        } catch (AuthenticationException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario o contrasena incorrectos");
        }

        Usuario usuario = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));

        String token = tokenService.generarToken(
                usuario.getUsername());

        return Map.of(
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "username", usuario.getUsername(),
                "rol", usuario.getRol(),
                "token", token,
                "tipoToken", "Bearer",
                "expiraEn", 7200
        );
    }

    // CONSULTAR USUARIO AUTENTICADO
    @GetMapping("/me")
    public Map<String, Object> obtenerUsuario(
            Principal principal) {

        Usuario usuario = usuarioRepository
                .findByUsername(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED));

        return Map.of(
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "username", usuario.getUsername(),
                "rol", usuario.getRol()
        );
    }

    // CERRAR SESION E INVALIDAR TOKEN
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestHeader("Authorization") String header) {

        if (!header.startsWith("Bearer ")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        tokenService.eliminarToken(header.substring(7));
    }
}