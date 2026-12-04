package be.profacile.pharmashare.rest.dto.request;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record ModificationPharmacieRequest(String nom, String adresse) { }
