package be.profacile.pharmashare.domain.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Jordan — compléter les annotations JPA, les champs et les accesseurs selon docs/sprint-2.md. */

    // Une pharmacie enregistrée dans la base
    @Entity                      // la classe correspond à une table
    @Table(name = "pharmacie")   // nom exact de la table

    public class Pharmacie {

        @Id                                                  // identifiant unique
        @GeneratedValue(strategy = GenerationType.IDENTITY)  // la base le numérote
        private Long id;

        @Column(name = "nom", nullable = false)      // obligatoire
        private String nom;

        @Column(name = "adresse", nullable = false)  // obligatoire
        private String adresse;

        // Facultative
        @Column(name = "date_derniere_publication")
        private LocalDateTime dateDernierePublication;

        public Pharmacie(){

        };


        public Long getId() {
            return id;
        }

        public String getAdresse() {
            return adresse;
        }

        public void setAdresse(String adresse) {
            this.adresse = adresse;
        }

        public LocalDateTime getDateDernierePublication() {
            return dateDernierePublication;
        }

        public void setDateDernierePublication(LocalDateTime dateDernierePublication) {
            this.dateDernierePublication = dateDernierePublication;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

}
