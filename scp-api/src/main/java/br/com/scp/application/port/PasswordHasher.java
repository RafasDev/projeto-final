package br.com.scp.application.port;

public interface PasswordHasher {
    String generateSalt();
    String hash(String rawPassword, String salt);
    boolean matches(String rawPassword, String salt, String expectedHash);
}
