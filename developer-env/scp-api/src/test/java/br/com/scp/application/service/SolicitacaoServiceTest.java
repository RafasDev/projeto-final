package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import br.com.scp.application.dto.DecisaoSolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoRequest;
import br.com.scp.application.dto.SolicitacaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Ajuste;
import br.com.scp.domain.model.Ausencia;
import br.com.scp.domain.model.Decisao;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Marcacao;
import br.com.scp.domain.model.Solicitacao;
import br.com.scp.domain.model.enums.NivelDecisao;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.StatusSolicitacao;
import br.com.scp.domain.model.enums.TipoMarcacao;
import br.com.scp.domain.model.enums.TipoSolicitacao;
import br.com.scp.domain.repository.DecisaoRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.MarcacaoRepository;
import br.com.scp.domain.repository.SolicitacaoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    private static final Long FUNCIONARIO_ID = 1L;
    private static final Long GESTOR_ID = 2L;
    private static final Long RH_ID = 3L;

    @Mock
    private SolicitacaoRepository solicitacaoRepository;
    @Mock
    private DecisaoRepository decisaoRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;
    @Mock
    private MarcacaoRepository marcacaoRepository;
    @Mock
    private ApuracaoDiariaService apuracaoDiariaService;

    private SolicitacaoService service;

    @BeforeEach
    void setUp() {
        service = new SolicitacaoService(
                solicitacaoRepository,
                decisaoRepository,
                funcionarioRepository,
                marcacaoRepository,
                apuracaoDiariaService,
                FIXED_CLOCK);
    }

    @Test
    void deveCriarAjusteParaFuncionarioComGestorNoNivelGestor() {
        LocalDate data = LocalDate.of(2026, 12, 9);
        Funcionario func = criarFuncionario(FUNCIONARIO_ID, PerfilAcesso.FUNCIONARIO, GESTOR_ID);
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(func));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, data.atStartOfDay(), data.atTime(LocalTime.MAX)))
                .thenReturn(List.of());
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(inv -> {
            Solicitacao s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        SolicitacaoRequest request = new SolicitacaoRequest(
                FUNCIONARIO_ID, TipoSolicitacao.AJUSTE, data, " Esqueci saída ",
                TipoMarcacao.SAIDA, LocalTime.of(17, 0), null);
        SolicitacaoResponse response = service.criar(request);

        assertEquals(10L, response.id());
        assertEquals(StatusSolicitacao.PENDENTE, response.status());
        assertEquals(NivelDecisao.GESTOR, response.nivelDecisao());
    }

    @Test
    void deveCriarAjusteDeGestorDiretoNoNivelRhECriarAusenciaNoNivelRh() {
        LocalDate data = LocalDate.of(2026, 12, 9);
        Funcionario gestor = criarFuncionario(GESTOR_ID, PerfilAcesso.GESTOR, null);
        when(funcionarioRepository.findById(GESTOR_ID)).thenReturn(Optional.of(gestor));
        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                GESTOR_ID, data.atStartOfDay(), data.atTime(LocalTime.MAX)))
                .thenReturn(List.of());
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(inv -> inv.getArgument(0));

        SolicitacaoResponse ajusteGestor = service.criar(new SolicitacaoRequest(
                GESTOR_ID, TipoSolicitacao.AJUSTE, data, "Esquecimento",
                TipoMarcacao.ENTRADA, LocalTime.of(8, 0), null));
        SolicitacaoResponse ausencia = service.criar(new SolicitacaoRequest(
                GESTOR_ID, TipoSolicitacao.AUSENCIA, data, "Consulta médica", null, null, null));

        assertEquals(NivelDecisao.RH, ajusteGestor.nivelDecisao());
        assertEquals(NivelDecisao.RH, ausencia.nivelDecisao());
    }

    @Test
    void deveRejeitarAjusteSemCamposObrigatoriosOuComMarcacaoDuplicada() {
        LocalDate data = LocalDate.of(2026, 12, 9);
        Funcionario func = criarFuncionario(FUNCIONARIO_ID, PerfilAcesso.FUNCIONARIO, GESTOR_ID);
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(func));

        SolicitacaoRequest semHorario = new SolicitacaoRequest(
                FUNCIONARIO_ID, TipoSolicitacao.AJUSTE, data, "Justificativa",
                TipoMarcacao.SAIDA, null, null);
        assertThrows(BusinessRuleException.class, () -> service.criar(semHorario));

        when(marcacaoRepository.findByFuncionarioIdAndDataHoraBetween(
                FUNCIONARIO_ID, data.atStartOfDay(), data.atTime(LocalTime.MAX)))
                .thenReturn(List.of(new Marcacao(
                        1L, FUNCIONARIO_ID, TipoMarcacao.SAIDA,
                        LocalDateTime.of(data, LocalTime.of(17, 0)), "WEB", false, null)));

        SolicitacaoRequest duplicada = new SolicitacaoRequest(
                FUNCIONARIO_ID, TipoSolicitacao.AJUSTE, data, "Justificativa",
                TipoMarcacao.SAIDA, LocalTime.of(17, 30), null);
        assertThrows(BusinessRuleException.class, () -> service.criar(duplicada));
    }

    @Test
    void deveEncaminharAjusteRejeitadoPeloGestorAoRhEGerarMarcacaoQuandoRhAprovar() {
        LocalDate data = LocalDate.of(2026, 12, 9);
        Ajuste ajuste = criarAjustePendente(10L, NivelDecisao.GESTOR, data);
        Funcionario solicitante = criarFuncionario(FUNCIONARIO_ID, PerfilAcesso.FUNCIONARIO, GESTOR_ID);

        when(solicitacaoRepository.findById(10L)).thenReturn(Optional.of(ajuste));
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(solicitante));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(inv -> inv.getArgument(0));
        when(marcacaoRepository.save(any(Marcacao.class))).thenAnswer(inv -> {
            Marcacao m = inv.getArgument(0);
            m.setId(77L);
            return m;
        });

        SolicitacaoResponse aposGestor = service.decidir(
                10L, new DecisaoSolicitacaoRequest(null, false, "Verificar"), GESTOR_ID, PerfilAcesso.GESTOR);

        assertEquals(StatusSolicitacao.ENCAMINHADA_AO_RH, aposGestor.status());
        assertEquals(NivelDecisao.RH, aposGestor.nivelDecisao());

        SolicitacaoResponse aposRh = service.decidir(
                10L, new DecisaoSolicitacaoRequest(null, true, "Aprovado"), RH_ID, PerfilAcesso.RH);

        assertEquals(StatusSolicitacao.APROVADA, aposRh.status());
        assertEquals(77L, aposRh.marcacaoGeradaId());
        verify(decisaoRepository, times(2)).save(any(Decisao.class));
        verify(apuracaoDiariaService).apurarDia(FUNCIONARIO_ID, data);
    }

    @Test
    void deveValidarPermissoesEAutoDecisaoAoDecidir() {
        LocalDate data = LocalDate.of(2026, 12, 9);
        Ajuste ajuste = criarAjustePendente(10L, NivelDecisao.GESTOR, data);
        Funcionario solicitante = criarFuncionario(FUNCIONARIO_ID, PerfilAcesso.FUNCIONARIO, GESTOR_ID);
        when(solicitacaoRepository.findById(10L)).thenReturn(Optional.of(ajuste));
        when(funcionarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(solicitante));

        DecisaoSolicitacaoRequest aprovacao = new DecisaoSolicitacaoRequest(null, true, "Ok");

        assertThrows(BusinessRuleException.class, () ->
                service.decidir(10L, aprovacao, FUNCIONARIO_ID, PerfilAcesso.GESTOR));
        assertThrows(ForbiddenException.class, () ->
                service.decidir(10L, aprovacao, 99L, PerfilAcesso.GESTOR));
        assertThrows(ForbiddenException.class, () ->
                service.decidir(10L, aprovacao, GESTOR_ID, PerfilAcesso.FUNCIONARIO));
    }

    @Test
    void deveListarPorFiltroEBuscarPorId() {
        Ausencia ausencia = new Ausencia(
                20L, FUNCIONARIO_ID, LocalDateTime.now(FIXED_CLOCK), "Atestado",
                StatusSolicitacao.PENDENTE, LocalDate.of(2026, 12, 9), List.of());

        when(solicitacaoRepository.findByFuncionarioId(FUNCIONARIO_ID)).thenReturn(List.of(ausencia));
        when(solicitacaoRepository.findByStatus(StatusSolicitacao.PENDENTE)).thenReturn(List.of(ausencia));
        when(solicitacaoRepository.findAll()).thenReturn(List.of(ausencia));
        when(solicitacaoRepository.findById(20L)).thenReturn(Optional.of(ausencia));
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(1, service.listar(FUNCIONARIO_ID, null).size());
        assertEquals(1, service.listar(null, StatusSolicitacao.PENDENTE).size());
        assertEquals(1, service.listar(null, null).size());
        assertEquals(20L, service.buscarPorId(20L).id());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    private Funcionario criarFuncionario(Long id, PerfilAcesso perfil, Long gestorId) {
        Funcionario f = new Funcionario();
        f.setId(id);
        f.setPerfil(perfil);
        f.setGestorId(gestorId);
        return f;
    }

    private Ajuste criarAjustePendente(Long id, NivelDecisao nivel, LocalDate data) {
        Ajuste ajuste = new Ajuste();
        ajuste.setId(id);
        ajuste.setFuncionarioId(FUNCIONARIO_ID);
        ajuste.setDataSolicitacao(LocalDateTime.now(FIXED_CLOCK));
        ajuste.setJustificativa("Esquecimento");
        ajuste.setStatus(StatusSolicitacao.PENDENTE);
        ajuste.setNivelDecisao(nivel);
        ajuste.setDataReferencia(data);
        ajuste.setTipoMarcacao(TipoMarcacao.SAIDA);
        ajuste.setHorarioCorreto(LocalTime.of(17, 0));
        return ajuste;
    }
}
