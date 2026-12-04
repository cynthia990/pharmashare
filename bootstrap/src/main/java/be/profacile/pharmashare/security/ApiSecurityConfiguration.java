package be.profacile.pharmashare.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class ApiSecurityConfiguration {
    @Bean SecurityFilterChain apiSecurity(HttpSecurity http, CompteJwtConverter comptes) throws Exception {
        return http.csrf(csrf -> csrf.disable()) // Bearer uniquement, aucun cookie d'authentification.
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/medicaments", "/api/medicaments/{id}", "/api/pharmacies", "/api/pharmacies/{id}").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/medicaments", "/api/medicaments/**", "/api/partenaires", "/api/partenaires/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/partenaires/*/habilitation").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated().anyRequest().denyAll())
            .exceptionHandling(errors -> errors.accessDeniedHandler((request, response, error) -> {
                response.setStatus(403); response.setContentType("application/problem+json");
                response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Forbidden\",\"status\":403,\"detail\":\"Accès interdit\"}");
            }))
            .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.jwtAuthenticationConverter(comptes))
                .authenticationEntryPoint((request, response, error) -> {
                    response.setStatus(401); response.setHeader("WWW-Authenticate", "Bearer");
                    response.setContentType("application/problem+json");
                    response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Authentification requise ou jeton invalide\"}");
                }))
            .build();
    }
}
