package be.profacile.pharmashare.domain.dto.request;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationMedicamentRequest(String codeCnk, String nom, String principeActif) { }
