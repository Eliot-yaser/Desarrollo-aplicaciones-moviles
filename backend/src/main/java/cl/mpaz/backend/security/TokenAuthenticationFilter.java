package cl.mpaz.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

public class TokenAuthenticationFilter
        extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserDetailsService userDetailsService;

    public TokenAuthenticationFilter(
            TokenService tokenService,
            UserDetailsService userDetailsService) {

        this.tokenService = tokenService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null
                && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext()
                .getAuthentication() == null) {

            String token = header.substring(7);

            Optional<String> username =
                    tokenService.validarToken(token);

            if (username.isPresent()) {

                try {

                    UserDetails usuario = userDetailsService
                            .loadUserByUsername(username.get());

                    if (usuario.isEnabled()
                            && usuario.isAccountNonLocked()
                            && usuario.isAccountNonExpired()
                            && usuario.isCredentialsNonExpired()) {

                        var autenticacion =
                                UsernamePasswordAuthenticationToken
                                        .authenticated(
                                                usuario,
                                                null,
                                                usuario.getAuthorities()
                                        );

                        var contexto =
                                SecurityContextHolder
                                        .createEmptyContext();

                        contexto.setAuthentication(autenticacion);

                        SecurityContextHolder.setContext(contexto);
                    }

                } catch (UsernameNotFoundException e) {
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}