package be.profacile.pharmashare.rest.dto.response;

/** DTO HTTP de sortie : référence médicament, sans donnée de lot. */
public record MedicamentResponse(Long id, String codeCnk, String nom, String principeActif) { }