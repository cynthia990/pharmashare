package be.profacile.pharmashare.domain.security;

import be.profacile.pharmashare.domain.exception.AccesInterditException;
import org.springframework.stereotype.Service;
import java.util.Objects;

@Service
public class AutorisationPharmacie {
    public boolean autorise(CompteConnecte compte, Long pharmacieId) {
        return compte != null && pharmacieId != null && (compte.estAdmin()
            || (compte.role() == RoleCompte.PHARMACIE && Objects.equals(compte.pharmacieId(), pharmacieId)));
    }
    public void verifier(CompteConnecte compte, Long pharmacieId) {
        if (!autorise(compte, pharmacieId)) throw new AccesInterditException("Accès à cette pharmacie interdit");
    }
}
