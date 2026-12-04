package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationPartenaireMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationPartenaireRequest("Exemple", "Exemple", "Exemple", "Exemple");
        var entity = new CreationPartenaireMapper().toEntity(request);
        assertEquals(request.type(), entity.getType());
        assertEquals(request.pays(), entity.getPays());
        assertEquals(request.adresse(), entity.getAdresse());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nom(), entity.getNom());
    }
}
