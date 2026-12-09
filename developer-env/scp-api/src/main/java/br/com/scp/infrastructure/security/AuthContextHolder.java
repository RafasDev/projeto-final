package br.com.scp.infrastructure.security;

import br.com.scp.domain.exception.UnauthorizedException;

public final class AuthContextHolder {

    private static final ThreadLocal<AuthenticatedUser> CONTEXT = new ThreadLocal<>();

    private AuthContextHolder() {}

    public static void set(AuthenticatedUser user) {
        CONTEXT.set(user);
    }

    public static AuthenticatedUser getOrNull() {
        return CONTEXT.get();
    }

    public static AuthenticatedUser require() {
        AuthenticatedUser user = CONTEXT.get();
        if (user == null) {
            throw new UnauthorizedException("Usuário não autenticado.");
        }
        return user;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
