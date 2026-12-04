package be.profacile.pharmashare.rest.auth;

import java.util.UUID;
public record CompteResponse(UUID id, String email, String role, Long pharmacieId) { }
