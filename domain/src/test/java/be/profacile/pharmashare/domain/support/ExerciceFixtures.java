package be.profacile.pharmashare.domain.support;

import be.profacile.pharmashare.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import be.profacile.pharmashare.domain.security.*;

/** Fixtures fictives et vérification des effets, sans implémenter les services. */
public final class ExerciceFixtures {
    private ExerciceFixtures() {
    }
    public static final String EMAIL="compte@example.invalid";
    public static <T> T id(T entity,long value) {
        try {
            Class<?> type=entity.getClass();
            while(type!=null){
                try{
                    var f=type.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(entity,value);
                    return entity;
                }
                catch(NoSuchFieldException e){
                    type=type.getSuperclass();
                }
            }
            throw new IllegalStateException("Identifiant absent");
        }
        catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }
    public static <T> void echo(org.springframework.data.jpa.repository.JpaRepository<T,Long> repo) {
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        when(repo.saveAndFlush(any())).thenAnswer(i->i.getArgument(0));
    }
    public static void sansEcriture(Object repo) {
        assertFalse(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")||i.getMethod().getName().startsWith("delete")),"Un refus ne doit pas écrire en base");
    }
    public static void avecEcriture(Object repo) {
        assertTrue(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")),"L’action doit être persistée");
    }
    public static CompteConnecte adminCompte(){
        return new CompteConnecte(new UUID(0,1),EMAIL,RoleCompte.ADMIN,null);
    }
    public static CompteConnecte officine(long id){
        return new CompteConnecte(new UUID(0,2),EMAIL,RoleCompte.PHARMACIE,id);
    }
    public static Medicament medicament(){
        var m=id(new Medicament(),20);
        m.setCodeCnk("0012345");
        m.setNom("Médicament fictif");
        m.setPrincipeActif("Actif fictif");
        return m;
    }
    public static Pharmacie pharmacie(){
        var p=id(new Pharmacie(),10);
        p.setNom("Officine fictive");
        p.setAdresse("Adresse fictive");
        return p;
    }
    public static Lot lot(){
        var l=new Lot();
        l.setNumeroLot("LOT-FICTIF");
        l.setQuantite(5);
        l.setDatePeremption(LocalDate.now().plusMonths(6));
        l.setPrixNormal(new BigDecimal("10.00"));
        l.setPrixReduit(new BigDecimal("8.00"));
        return l;
    }
}
