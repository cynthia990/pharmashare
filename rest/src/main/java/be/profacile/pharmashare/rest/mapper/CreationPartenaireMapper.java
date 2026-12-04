package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Partenaire;
import be.profacile.pharmashare.rest.dto.request.CreationPartenaireRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationPartenaireMapper {

    public Partenaire toEntity(CreationPartenaireRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Partenaire entity = new Partenaire();
        entity.setNom(request.nom());
        entity.setType(request.type());
        entity.setPays(request.pays());
        entity.setAdresse(request.adresse());
        return entity;
    }
}
