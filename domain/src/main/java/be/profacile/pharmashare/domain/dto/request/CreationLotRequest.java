package be.profacile.pharmashare.domain.dto.request;

import java.time.LocalDate;
import java.math.BigDecimal;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationLotRequest(Long medicamentId, String numeroLot, LocalDate datePeremption,
        Integer quantite, BigDecimal prixNormal, BigDecimal prixReduit) { }
