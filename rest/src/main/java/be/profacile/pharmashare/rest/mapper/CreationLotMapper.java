package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.rest.dto.request.CreationLotRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationLotMapper {

    public Lot toEntity(CreationLotRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Lot entity = new Lot();
        entity.setNumeroLot(request.numeroLot());
        entity.setDatePeremption(request.datePeremption());
        if (request.quantite() != null) entity.setQuantite(request.quantite());
        entity.setPrixNormal(request.prixNormal());
        entity.setPrixReduit(request.prixReduit());
        return entity;
    }
}
