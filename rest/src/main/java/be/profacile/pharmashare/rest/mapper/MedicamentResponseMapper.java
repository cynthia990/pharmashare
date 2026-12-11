package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.rest.dto.response.MedicamentResponse;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class MedicamentResponseMapper {

    public MedicamentResponse toResponse(Medicament medicament) {
        return new MedicamentResponse(
                medicament.getId(),
                medicament.getCodeCnk(),
                medicament.getNom(),
                medicament.getPrincipeActif());
    }
}