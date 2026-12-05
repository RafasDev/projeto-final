package br.com.scp.infrastructure.config;

import br.com.scp.infrastructure.security.PerfilAuthorizationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final PerfilAuthorizationInterceptor perfilAuthorizationInterceptor;

    public WebMvcConfig(PerfilAuthorizationInterceptor perfilAuthorizationInterceptor) {
        this.perfilAuthorizationInterceptor = perfilAuthorizationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(perfilAuthorizationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login");
    }
}
