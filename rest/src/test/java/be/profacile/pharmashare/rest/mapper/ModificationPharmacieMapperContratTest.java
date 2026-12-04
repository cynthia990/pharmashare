package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ModificationPharmacieMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new ModificationPharmacieRequest("Exemple", "Exemple");
        var entity = new ModificationPharmacieMapper().toEntity(request);
        assertEquals(request.adresse(), entity.getAdresse());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nom(), entity.getNom());
        assertNull(entity.getDateDernierePublication(), "dateDernierePublication est fixé ou chargé par le service");
    }
}
