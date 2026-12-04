package be.profacile.pharmashare.domain.service.command;

import java.time.LocalDate;
import java.math.BigDecimal;

/** Commande métier : à construire depuis le DTO REST, sans annotations HTTP. */
public record CreationLot(Long medicamentId, String numeroLot, LocalDate datePeremption,
        Integer quantite, BigDecimal prixNormal, BigDecimal prixReduit) { }
