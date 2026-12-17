package br.com.scp;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "scp.seed.enabled=true")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ScpApiIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private Clock clock;

        private record AuthSession(String token, Long funcionarioId) {
        }

        private AuthSession login(String user, String senha) throws Exception {
                String body = """
                                {"login":"%s","senha":"%s"}
                                """.formatted(user, senha);
                MvcResult result = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isOk())
                                .andReturn();
                JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                return new AuthSession(json.get("token").asText(), json.get("funcionarioId").asLong());
        }

        @Test
        void deveAutenticarERespeitarControleDeAcessoPorPerfil() throws Exception {
                mockMvc.perform(get("/api/funcionarios"))
                                .andExpect(status().isUnauthorized());

                AuthSession func = login("ana.souza", "123456");

                // Endpoint exclusivo do RH deve bloquear perfil FUNCIONARIO
                mockMvc.perform(get("/api/usuarios")
                                .header("Authorization", "Bearer " + func.token()))
                                .andExpect(status().isForbidden());

                AuthSession rh = login("mariana.costa", "123456");
                mockMvc.perform(get("/api/usuarios")
                                .header("Authorization", "Bearer " + rh.token()))
                                .andExpect(status().isOk());
        }

        @Test
        void deveRegistrarPontoEmitirComprovanteEConsultarEspelho() throws Exception {
                AuthSession func = login("ana.souza", "123456");

                String entradaJson = """
                                {"funcionarioId":%d,"tipo":"ENTRADA","dispositivo":"WEB_ANGULAR"}
                                """.formatted(func.funcionarioId());

                mockMvc.perform(post("/api/marcacoes")
                                .header("Authorization", "Bearer " + func.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(entradaJson))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.marcacao.id", notNullValue()))
                                .andExpect(jsonPath("$.comprovante", containsString("COMPROVANTE DE PONTO")));

                LocalDate hoje = LocalDate.now(clock);
                mockMvc.perform(get("/api/espelhos/{funcionarioId}", func.funcionarioId())
                                .param("inicio", hoje.toString())
                                .param("fim", hoje.toString())
                                .header("Authorization", "Bearer " + func.token()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.funcionarioId").value(func.funcionarioId()))
                                .andExpect(jsonPath("$.dias", hasSize(1)))
                                .andExpect(jsonPath("$.dias[0].marcacoes", hasSize(1)));
        }

        @Test
        void deveEncaminharAjusteRejeitadoPeloGestorAoRhEGerarMarcacaoQuandoAprovado() throws Exception {
                AuthSession func = login("ana.souza", "123456");
                AuthSession gestor = login("carlos.lima", "123456");
                AuthSession rh = login("mariana.costa", "123456");

                LocalDate ontem = LocalDate.now(clock).minusDays(1);
                String solicitacaoJson = """
                                {
                                  "funcionarioId": %d,
                                  "tipo": "AJUSTE",
                                  "dataReferencia": "%s",
                                  "justificativa": "Esqueci de bater a saída",
                                  "tipoMarcacao": "SAIDA",
                                  "horarioCorreto": "17:00:00"
                                }
                                """.formatted(func.funcionarioId(), ontem);

                MvcResult criadaRes = mockMvc.perform(post("/api/solicitacoes")
                                .header("Authorization", "Bearer " + func.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(solicitacaoJson))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.status").value("PENDENTE"))
                                .andExpect(jsonPath("$.nivelDecisao").value("GESTOR"))
                                .andReturn();

                Long solicitacaoId = objectMapper.readTree(criadaRes.getResponse().getContentAsString()).get("id")
                                .asLong();

                // Gestor rejeita -> encaminha automaticamente ao RH
                mockMvc.perform(post("/api/solicitacoes/{id}/decisao", solicitacaoId)
                                .header("Authorization", "Bearer " + gestor.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"aprovada\":false,\"comentario\":\"Verificar horário\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("ENCAMINHADA_AO_RH"))
                                .andExpect(jsonPath("$.nivelDecisao").value("RH"))
                                .andExpect(jsonPath("$.decisoes", hasSize(1)));

                // RH aprova -> gera nova marcação e mantém histórico das 2 decisões
                mockMvc.perform(post("/api/solicitacoes/{id}/decisao", solicitacaoId)
                                .header("Authorization", "Bearer " + rh.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"aprovada\":true,\"comentario\":\"Aprovado pelo RH\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("APROVADA"))
                                .andExpect(jsonPath("$.marcacaoGeradaId", notNullValue()))
                                .andExpect(jsonPath("$.decisoes", hasSize(2)));
        }

        @Test
        void deveImpedirAutoDecisaoECriarJornadaEInativarFuncionario() throws Exception {
                AuthSession gestor = login("carlos.lima", "123456");
                AuthSession rh = login("mariana.costa", "123456");

                // Ajuste do próprio gestor vai direto ao RH; se ele tentar decidir a si mesmo
                // -> 422
                String ajusteGestor = """
                                {
                                  "funcionarioId": %d,
                                  "tipo": "AJUSTE",
                                  "dataReferencia": "%s",
                                  "justificativa": "Esquecimento",
                                  "tipoMarcacao": "ENTRADA",
                                  "horarioCorreto": "08:00:00"
                                }
                                """.formatted(gestor.funcionarioId(), LocalDate.now(clock));
                MvcResult res = mockMvc.perform(post("/api/solicitacoes")
                                .header("Authorization", "Bearer " + gestor.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(ajusteGestor))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.nivelDecisao").value("RH"))
                                .andReturn();
                Long solId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

                mockMvc.perform(post("/api/solicitacoes/{id}/decisao", solId)
                                .header("Authorization", "Bearer " + gestor.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"aprovada\":true,\"comentario\":\"Tentativa\"}"))
                                .andExpect(status().isUnprocessableEntity());

                // RH cria nova jornada de trabalho
                String jornadaJson = """
                                {
                                  "nome": "Meio Período 4h",
                                  "cargaHorariaDiariaMinutos": 240,
                                  "horaEntrada": "08:00:00",
                                  "horaSaida": "12:00:00",
                                  "intervaloMinutos": 0,
                                  "diasTrabalho": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"]
                                }
                                """;
                mockMvc.perform(post("/api/jornadas")
                                .header("Authorization", "Bearer " + rh.token())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jornadaJson))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.nome").value("Meio Período 4h"));

                // Inativação de funcionário preserva histórico
                mockMvc.perform(patch("/api/funcionarios/2/inativar")
                                .header("Authorization", "Bearer " + rh.token()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.ativo").value(false));
        }
}