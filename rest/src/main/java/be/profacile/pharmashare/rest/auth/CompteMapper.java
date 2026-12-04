package be.profacile.pharmashare.rest.auth;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import org.springframework.stereotype.Component;
@Component
public class CompteMapper {
    public CompteResponse toResponse(CompteConnecte compte) {
        return new CompteResponse(compte.id(), compte.email(), compte.role().name(), compte.pharmacieId());
    }
}
