package be.profacile.pharmashare.domain.dto.request;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationPartenaireRequest(String nom, String type, String pays, String adresse) { }
