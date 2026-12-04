package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationMedicamentMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationMedicamentRequest("0012345", "Exemple", "Exemple");
        var entity = new CreationMedicamentMapper().toEntity(request);
        assertEquals(request.nom(), entity.getNom());
        assertEquals(request.principeActif(), entity.getPrincipeActif());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.codeCnk(), entity.getCodeCnk());
        assertEquals("0012345", entity.getCodeCnk(), "Le CNK garde ses zéros initiaux");
    }
}
