package be.profacile.pharmashare.rest.auth;

import jakarta.validation.constraints.*;
public record ConnexionRequest(@NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Size(max = 72) String motDePasse) {
    @Override public String toString() { return "ConnexionRequest[identifiants masqués]"; }
}
