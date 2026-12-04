package be.profacile.pharmashare.domain.model;

import be.profacile.pharmashare.domain.security.*;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "compte")
public class Compte {
    @Id private UUID id;
    @Column(name = "email", nullable = false, unique = true, length = 254) private String email;
    @Column(name = "mot_de_passe_hash", nullable = false, length = 255) private String motDePasseHash;
    @Enumerated(EnumType.STRING) @Column(name = "role", nullable = false, length = 20) private RoleCompte role;
    @Column(name = "actif", nullable = false) private boolean actif;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "pharmacie_id") private Pharmacie pharmacie;
    protected Compte() { }
    public Compte(String email, String hash, RoleCompte role, Pharmacie pharmacie) {
        if (role == null || (role == RoleCompte.PHARMACIE) != (pharmacie != null)) {
            throw new IllegalArgumentException("Un compte PHARMACIE doit être rattaché à une pharmacie ; ADMIN ne l'est pas");
        }
        this.id = UUID.randomUUID(); this.email = email.strip().toLowerCase(Locale.ROOT);
        this.motDePasseHash = hash; this.role = role; this.pharmacie = pharmacie; this.actif = true;
    }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public RoleCompte getRole() { return role; }
    public boolean isActif() { return actif; }
    public void desactiver() { actif = false; }
    public CompteConnecte identite() {
        return new CompteConnecte(id, email, role, pharmacie == null ? null : pharmacie.getId());
    }
}
