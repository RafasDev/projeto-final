package br.com.scp;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    private record AuthSession(String token, Long funcionarioId) {}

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

        mockMvc.perform(get("/api/auditoria")
                        .header("Authorization", "Bearer " + func.token()))
                .andExpect(status().isForbidden());

        AuthSession rh = login("mariana.costa", "123456");
        mockMvc.perform(get("/api/auditoria")
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk());
    }

    @Test
    void deveRegistrarPontoEmitirComprovanteEDetectarInconsistencia() throws Exception {
        AuthSession func = login("ana.souza", "123456");

        String entradaJson = """
                {"funcionarioId":%d,"tipo":"ENTRADA","dispositivo":"WEB_ANGULAR"}
                """.formatted(func.funcionarioId());

        mockMvc.perform(post("/api/marcacoes")
                        .header("Authorization", "Bearer " + func.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entradaJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comprovante", containsString("COMPROVANTE DE PONTO")))
                .andExpect(jsonPath("$.inconsistenciasDetectadas", hasSize(0)));

        // Segunda entrada seguida gera inconsistência DUAS_ENTRADAS_SEGUIDAS e notificação (RF14, RF40)
        mockMvc.perform(post("/api/marcacoes")
                        .header("Authorization", "Bearer " + func.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entradaJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inconsistenciasDetectadas", hasSize(1)))
                .andExpect(jsonPath("$.inconsistenciasDetectadas[0].tipo").value("DUAS_ENTRADAS_SEGUIDAS"));

        mockMvc.perform(get("/api/notificacoes")
                        .header("Authorization", "Bearer " + func.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void deveEncaminharAjusteRejeitadoPeloGestorAoRhEGerarMarcacaoQuandoAprovado() throws Exception {
        AuthSession func = login("ana.souza", "123456");
        AuthSession gestor = login("carlos.lima", "123456");
        AuthSession rh = login("mariana.costa", "123456");

        LocalDate ontem = LocalDate.now().minusDays(1);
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

        Long solicitacaoId = objectMapper.readTree(criadaRes.getResponse().getContentAsString()).get("id").asLong();

        // Gestor rejeita -> encaminha automaticamente ao RH (RN12)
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
    void deveImpedirAutoDecisaoEAutorizarHoraExtraNoLimite() throws Exception {
        AuthSession gestor = login("carlos.lima", "123456");
        AuthSession func = login("ana.souza", "123456");

        // Ajuste do próprio gestor vai direto ao RH; se ele tentar decidir a si mesmo -> 422 (RN10)
        String ajusteGestor = """
                {
                  "funcionarioId": %d,
                  "tipo": "AJUSTE",
                  "dataReferencia": "%s",
                  "justificativa": "Esquecimento",
                  "tipoMarcacao": "ENTRADA",
                  "horarioCorreto": "08:00:00"
                }
                """.formatted(gestor.funcionarioId(), LocalDate.now());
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

        // Hora extra > 120 min deve falhar (RN07)
        mockMvc.perform(post("/api/horas-extras")
                        .header("Authorization", "Bearer " + gestor.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"funcionarioId":%d,"data":"2026-12-07","horasAutorizadasMin":150}
                                """.formatted(func.funcionarioId())))
                .andExpect(status().isUnprocessableEntity());

        // Hora extra <= 120 min funciona (UC05)
        mockMvc.perform(post("/api/horas-extras")
                        .header("Authorization", "Bearer " + gestor.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"funcionarioId":%d,"data":"2026-12-07","horasAutorizadasMin":60}
                                """.formatted(func.funcionarioId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.horasAutorizadasMin").value(60));
    }

    @Test
    void deveFecharMesGerarCsvAlterarPosFechamentoEConsultarIndicadores() throws Exception {
        AuthSession gestor = login("carlos.lima", "123456");
        AuthSession rh = login("mariana.costa", "123456");

        String periodo = "2026-11";
        mockMvc.perform(get("/api/fechamentos/{periodo}/pendencias", periodo)
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aptoParaFechamento").value(true));

        mockMvc.perform(post("/api/fechamentos/{periodo}/fechar", periodo)
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"))
                .andExpect(jsonPath("$.arquivos", hasSize(1)));

        mockMvc.perform(get("/api/fechamentos/{periodo}/arquivo", periodo)
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("matricula;nome;periodo;")));

        // Alteração pós-fechamento gera versão 2 do arquivo CSV (RF37, RF38)
        mockMvc.perform(post("/api/fechamentos/{periodo}/alteracoes", periodo)
                        .header("Authorization", "Bearer " + rh.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"justificativa\":\"Ajuste retroativo autorizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.arquivos", hasSize(2)));

        // Indicadores de equipe (UC06)
        mockMvc.perform(get("/api/indicadores?inicio=2026-11-01&fim=2026-11-30")
                        .header("Authorization", "Bearer " + gestor.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Inativação de funcionário preserva histórico (DER)
        mockMvc.perform(patch("/api/funcionarios/2/inativar")
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        // Auditoria (UC10)
        mockMvc.perform(get("/api/auditoria")
                        .header("Authorization", "Bearer " + rh.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }
}
