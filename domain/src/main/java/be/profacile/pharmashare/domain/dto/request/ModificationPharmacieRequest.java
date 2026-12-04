package be.profacile.pharmashare.domain.dto.request;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record ModificationPharmacieRequest(String nom, String adresse) { }
