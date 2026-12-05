package br.com.scp.infrastructure.security;

import br.com.scp.domain.model.enums.PerfilAcesso;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePerfil {
    PerfilAcesso[] value();
}
