package be.profacile.pharmashare.security;

import be.profacile.pharmashare.domain.security.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Utilisable avec @PreAuthorize("@accesPharmacie.autorise(authentication, #id)"). */
@Component("accesPharmacie")
public class AccesPharmacie {
    private final AutorisationPharmacie autorisation;
    public AccesPharmacie(AutorisationPharmacie autorisation) { this.autorisation = autorisation; }
    public boolean autorise(Authentication authentication, Long id) {
        return authentication != null && authentication.isAuthenticated()
            && authentication.getPrincipal() instanceof CompteConnecte compte && autorisation.autorise(compte, id);
    }
}
