package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.rest.dto.request.CreationMedicamentRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationMedicamentMapper {

    public Medicament toEntity(CreationMedicamentRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Medicament entity = new Medicament();
        entity.setCodeCnk(request.codeCnk());
        entity.setNom(request.nom());
        entity.setPrincipeActif(request.principeActif());
        return entity;
    }
}
