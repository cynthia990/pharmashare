package be.profacile.pharmashare.domain.service.command;

/** Commande métier : à construire depuis le DTO REST, sans annotations HTTP. Un champ null conserve sa valeur. */
public record ModificationPharmacie(String nom, String adresse) { }
