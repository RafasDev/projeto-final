package br.com.scp.infrastructure.security;

import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.model.enums.PerfilAcesso;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class PerfilAuthorizationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequirePerfil requirePerfil = handlerMethod.getMethodAnnotation(RequirePerfil.class);
        if (requirePerfil == null) {
            requirePerfil = handlerMethod.getBeanType().getAnnotation(RequirePerfil.class);
        }
        if (requirePerfil == null) {
            return true;
        }
        AuthenticatedUser user = AuthContextHolder.require();
        boolean allowed = Arrays.stream(requirePerfil.value())
                .anyMatch(p -> p == user.perfil());
        if (!allowed) {
            throw new ForbiddenException("Acesso negado: perfil " + user.perfil() + " não autorizado para esta operação.");
        }
        return true;
    }
}
