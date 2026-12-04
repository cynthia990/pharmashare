package be.profacile.pharmashare.rest.auth;

import be.profacile.pharmashare.domain.security.CompteConnecte;
/** Port fourni par bootstrap : le contrôleur ne construit pas les JWT. */
public interface EmissionJeton { JetonResponse emettre(CompteConnecte compte); }
