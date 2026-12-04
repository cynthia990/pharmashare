package be.profacile.pharmashare.domain.security;

/** Port de hachage : aucune dépendance HTTP ou JWT dans domain. */
public interface MotsDePasse {
    String encoder(String brut);
    boolean correspond(String brut, String hash);
    boolean correspondAuHashFactice(String brut);
}
