package be.profacile.pharmashare.domain.repository;

import be.profacile.pharmashare.domain.model.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CompteRepository extends JpaRepository<Compte, UUID> {
    Optional<Compte> findByEmail(String email);
    boolean existsByEmail(String email);
}
