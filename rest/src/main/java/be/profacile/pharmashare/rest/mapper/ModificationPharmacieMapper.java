package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.rest.dto.request.ModificationPharmacieRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class ModificationPharmacieMapper {

    public Pharmacie toEntity(ModificationPharmacieRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Pharmacie entity = new Pharmacie();
        entity.setNom(request.nom());
        entity.setAdresse(request.adresse());
        return entity;
    }
}
