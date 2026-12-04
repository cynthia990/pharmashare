package be.profacile.pharmashare.rest.auth;

public record JetonResponse(String accessToken, String tokenType, long expiresIn) {
    @Override public String toString() { return "JetonResponse[jeton masqué]"; }
}
