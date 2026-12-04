package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationLotMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationLotRequest(10L, "Exemple", java.time.LocalDate.now().plusDays(3), 2, new java.math.BigDecimal("25.00"), new java.math.BigDecimal("25.00"));
        var entity = new CreationLotMapper().toEntity(request);
        assertEquals(request.datePeremption(), entity.getDatePeremption());
        assertEquals(request.quantite(), entity.getQuantite());
        assertEquals(request.prixNormal(), entity.getPrixNormal());
        assertEquals(request.prixReduit(), entity.getPrixReduit());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.numeroLot(), entity.getNumeroLot());
        assertNull(entity.getStatut(), "statut est fixé ou chargé par le service");
        assertNull(entity.getPharmacie(), "pharmacie est fixé ou chargé par le service");
        assertNull(entity.getMedicament(), "medicament est fixé ou chargé par le service");
    }
}
