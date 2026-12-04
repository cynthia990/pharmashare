package be.profacile.pharmashare.domain.service.command;

/** Commande métier : à construire depuis le DTO REST, sans annotations HTTP. */
public record CreationPartenaire(String nom, String type, String pays, String adresse) { }
