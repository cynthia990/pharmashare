package be.profacile.pharmashare.rest.dto.request;

import java.time.LocalDate;
import java.math.BigDecimal;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationLotRequest(Long medicamentId, String numeroLot, LocalDate datePeremption,
        Integer quantite, BigDecimal prixNormal, BigDecimal prixReduit) { }
