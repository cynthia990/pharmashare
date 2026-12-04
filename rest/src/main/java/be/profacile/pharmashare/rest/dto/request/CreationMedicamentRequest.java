package be.profacile.pharmashare.rest.dto.request;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationMedicamentRequest(String codeCnk, String nom, String principeActif) { }
