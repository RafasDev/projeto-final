package br.com.scp.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI scpOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SCP API — Sistema de Controle de Ponto")
                        .version("1.0.0")
                        .description("""
                                API REST simplificada para o Sistema de Controle de Ponto (SCP), \
                                estruturada com Arquitetura Limpa para consumo por frontend Angular.
                                Inclui CRUD completo de Jornadas, Funcionários, Feriados, Marcações e \
                                Solicitações (Ajustes e Ausências), além do Espelho de Ponto.""")
                        .contact(new Contact()
                                .name("Equipe SCP")
                                .email("contato@scp.local")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Ambiente Local")
                ));
    }
}
