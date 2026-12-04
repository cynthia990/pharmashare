package be.profacile.pharmashare.security;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.rest.auth.EmissionJeton;
import be.profacile.pharmashare.rest.auth.JetonResponse;
/** Contrat de l’émission JWT, compatible avec le port REST existant. */
public interface JwtEmissionService extends EmissionJeton {
    @Override JetonResponse emettre(CompteConnecte compte);
}
