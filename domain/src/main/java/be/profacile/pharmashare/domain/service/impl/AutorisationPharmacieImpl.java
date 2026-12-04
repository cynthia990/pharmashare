package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.security.*;

import be.profacile.pharmashare.domain.exception.AccesInterditException;
import org.springframework.stereotype.Service;
import java.util.Objects;

@Service
public class AutorisationPharmacieImpl implements AutorisationPharmacie {
    @Override
    public boolean autorise(CompteConnecte compte, Long pharmacieId) {
        return compte != null && pharmacieId != null && (compte.estAdmin()
            || (compte.role() == RoleCompte.PHARMACIE && Objects.equals(compte.pharmacieId(), pharmacieId)));
    }
    @Override
    public void verifier(CompteConnecte compte, Long pharmacieId) {
        if (!autorise(compte, pharmacieId)) throw new AccesInterditException("Accès à cette pharmacie interdit");
    }
}
