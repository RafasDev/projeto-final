package br.com.scp.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI scpOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SCP API — Sistema de Controle de Ponto")
                        .version("1.1.0")
                        .description("""
                                API REST do Sistema de Controle de Ponto (SCP), alinhada aos Casos de Uso (UC01–UC10), \
                                Diagrama de Classes (v1.1) e DER (v1.1), estruturada com Arquitetura Limpa.""")
                        .contact(new Contact()
                                .name("Equipe SCP")
                                .email("contato@scp.local")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Ambiente Local")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(
                        SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
