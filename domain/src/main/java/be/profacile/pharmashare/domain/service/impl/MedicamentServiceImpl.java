package be.profacile.pharmashare.domain.service.impl;
import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;
import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import be.profacile.pharmashare.domain.service.MedicamentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import be.profacile.pharmashare.domain.exception.AccesInterditException;
import be.profacile.pharmashare.domain.exception.ConflitMetierException;

/** PHARMA-15 — Cynthia : compléter les étapes TODO sans changer le contrat. */
@Service
@Transactional(readOnly = true)
public class MedicamentServiceImpl implements MedicamentService {
    private final MedicamentRepository medicaments;

    public MedicamentServiceImpl(MedicamentRepository medicaments) {
        this.medicaments = medicaments;
    }

    // Contrat de référence : MedicamentServiceExerciceTest (-Pexercices-services).
    // UML : Scénario de recherche ; activité « saisir le filtre → rechercher → afficher ».
    @Override
    public List<Medicament> rechercher(String codeCnk) {
        if (codeCnk == null || codeCnk.isBlank()) {
            return medicaments.findAll();
        }
        if (!codeCnk.matches("\\d{7}")) {
            throw new IllegalArgumentException("Le code CNK doit contenir exactement 7 chiffres.");
        }
        return medicaments.findByCodeCnk(codeCnk)
                .map(List::of)
                .orElse(List.of());
    }

    // Contrat de référence : MedicamentServiceExerciceTest (-Pexercices-services).
    // UML : Séquence de consultation : service → repository → entité, alternative « absent ».
    @Override
    public Medicament consulter(Long id) {

            if (id == null || id <= 0) {
                throw new IllegalArgumentException("L'identifiant doit être strictement positif.");
            }
            return medicaments.findById(id)
                    .orElseThrow(() -> new RessourceIntrouvableException("Médicament introuvable : " + id));
        }
        // TODO 1. Vérifier que id est présent et strictement positif ; sinon lever IllegalArgumentException.
        // TODO 2. Charger le médicament avec medicaments.findById(id).
        // TODO 3. Si absent, lever RessourceIntrouvableException : le gestionnaire REST produira 404.
        // TODO 4. Retourner le médicament au contrôleur via le mapper ; ne pas ajouter de données de lot au référentiel.



    // Contrat de référence : MedicamentServiceExerciceTest (-Pexercices-services).
    // UML : Scénario de création d’une référence ; activité de validation puis séquence de sauvegarde.
    @Override
    @Transactional
    public Medicament creer(Medicament donnees, CompteConnecte compte) {

        // Contrat de référence : MedicamentServiceExerciceTest (-Pexercices-services).
        // UML : Scénario de création d’une référence ; activité de validation puis séquence de sauvegarde.

            if (compte == null || !compte.estAdmin()) {
                throw new AccesInterditException("Seul un administrateur peut créer un médicament.");
            }
            if (donnees == null) {
                throw new IllegalArgumentException("Les données du médicament sont obligatoires.");
            }
            String codeCnk = donnees.getCodeCnk();
            if (codeCnk == null || !codeCnk.matches("\\d{7}")) {
                throw new IllegalArgumentException("Le code CNK doit contenir exactement 7 chiffres.");
            }
            if (texteInvalide(donnees.getNom()) || texteInvalide(donnees.getPrincipeActif())) {
                throw new IllegalArgumentException("Le nom et le principe actif sont obligatoires (255 caractères maximum).");
            }
            if (medicaments.findByCodeCnk(codeCnk).isPresent()) {
                throw new ConflitMetierException("Ce code CNK existe déjà : " + codeCnk);
            }
            Medicament medicament = new Medicament();
            medicament.setCodeCnk(codeCnk);
            medicament.setNom(donnees.getNom());
            medicament.setPrincipeActif(donnees.getPrincipeActif());
            return medicaments.saveAndFlush(medicament);
        }

        private static boolean texteInvalide(String valeur) {
            return valeur == null || valeur.isBlank() || valeur.length() > 255;
        }
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Vérifier côté service que compte est présent et compte.estAdmin() ; sinon AccesInterditException. Ne pas recevoir le rôle dans donnees.
        // TODO 2. Vérifier que donnees est présente ; contrôler CNK de 7 chiffres, nom et principeActif non blancs et de longueur compatible avec les colonnes (255).
        // TODO 3. Rechercher le CNK avec medicaments.findByCodeCnk ; si déjà utilisé, lever ConflitMetierException.
        // TODO 4. Construire Medicament, renseigner codeCnk, nom et principeActif ; laisser JPA générer id.
        // TODO 5. Appeler medicaments.saveAndFlush : la contrainte unique SQL reste indispensable en cas de créations concurrentes.
        // TODO 6. Retourner l’entité sauvegardée ; le contrôleur futur renverra un DTO et 201. Ne pas ajouter de prix ou de péremption, portés par Lot.

}
