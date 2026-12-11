
package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.MedicamentService;
import be.profacile.pharmashare.rest.dto.request.CreationMedicamentRequest;
import be.profacile.pharmashare.rest.dto.response.MedicamentResponse;
import be.profacile.pharmashare.rest.mapper.CreationMedicamentMapper;
import be.profacile.pharmashare.rest.mapper.MedicamentResponseMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

        import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/medicaments")
public class MedicamentController {
    private final MedicamentService service;
    private final CreationMedicamentMapper creationMapper;
    private final MedicamentResponseMapper reponseMapper;

    public MedicamentController(MedicamentService service,
                                CreationMedicamentMapper creationMapper,
                                MedicamentResponseMapper reponseMapper) {
        this.service = service;
        this.creationMapper = creationMapper;
        this.reponseMapper = reponseMapper;
    }

    @GetMapping
    public List<MedicamentResponse> rechercher(@RequestParam(required = false) String codeCnk) {
        return service.rechercher(codeCnk).stream().map(reponseMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public MedicamentResponse consulter(@PathVariable Long id) {
        return reponseMapper.toResponse(service.consulter(id));
    }

    @PostMapping
    public ResponseEntity<MedicamentResponse> creer(@RequestBody CreationMedicamentRequest request,
                                                    @AuthenticationPrincipal CompteConnecte compte) {
        Medicament cree = service.creer(creationMapper.toEntity(request), compte);
        return ResponseEntity.created(URI.create("/api/medicaments/" + cree.getId()))
                .body(reponseMapper.toResponse(cree));
    }
}