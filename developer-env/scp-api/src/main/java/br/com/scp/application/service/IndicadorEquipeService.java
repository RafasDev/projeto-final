package br.com.scp.application.service;

import br.com.scp.application.dto.IndicadorEquipeResponse;
import br.com.scp.application.dto.IndicadorEquipeResponse.IndicadorColaboradorResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ApuracaoDiaria;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.repository.ApuracaoDiariaRepository;
import br.com.scp.domain.repository.FuncionarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class IndicadorEquipeService {

    private final FuncionarioRepository funcionarioRepository;
    private final ApuracaoDiariaRepository apuracaoRepository;

    public IndicadorEquipeService(
            FuncionarioRepository funcionarioRepository,
            ApuracaoDiariaRepository apuracaoRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.apuracaoRepository = apuracaoRepository;
    }

    public List<IndicadorEquipeResponse> consultar(
            Long gestorIdParam,
            LocalDate inicio,
            LocalDate fim,
            Long usuarioFuncionarioId,
            PerfilAcesso perfilLogado) {
        if (inicio.isAfter(fim)) {
            throw new BusinessRuleException("Data inicial não pode ser posterior à data final.");
        }

        if (perfilLogado == PerfilAcesso.GESTOR) {
            if (gestorIdParam != null && !gestorIdParam.equals(usuarioFuncionarioId)) {
                throw new ForbiddenException("O gestor só pode acompanhar indicadores da sua própria equipe (RF39).");
            }
            return List.of(calcularParaGestor(usuarioFuncionarioId, inicio, fim));
        }

        if (perfilLogado == PerfilAcesso.RH) {
            if (gestorIdParam != null) {
                return List.of(calcularParaGestor(gestorIdParam, inicio, fim));
            }
            return funcionarioRepository.findByPerfilAndAtivoTrue(PerfilAcesso.GESTOR).stream()
                    .map(g -> calcularParaGestor(g.getId(), inicio, fim))
                    .toList();
        }

        throw new ForbiddenException("Apenas Gestor e RH podem consultar indicadores de equipe.");
    }

    private IndicadorEquipeResponse calcularParaGestor(Long gestorId, LocalDate inicio, LocalDate fim) {
        Funcionario gestor = funcionarioRepository.findById(gestorId)
                .orElseThrow(() -> new ResourceNotFoundException("Gestor", gestorId));
        List<Funcionario> equipe = funcionarioRepository.findByGestorId(gestorId);
        List<Long> ids = equipe.stream().map(Funcionario::getId).toList();

        Map<Long, List<ApuracaoDiaria>> apuracoesPorFunc = apuracaoRepository
                .findByFuncionarioIdInAndDataBetween(ids, inicio, fim)
                .stream()
                .collect(Collectors.groupingBy(ApuracaoDiaria::getFuncionarioId));

        int totalAtrasos = 0;
        int totalFaltasInjust = 0;
        int totalFaltasJust = 0;
        int totalExtras = 0;
        List<IndicadorColaboradorResponse> colaboradores = new ArrayList<>();

        for (Funcionario f : equipe) {
            List<ApuracaoDiaria> lista = apuracoesPorFunc.getOrDefault(f.getId(), List.of());
            int atrasos = lista.stream().mapToInt(ApuracaoDiaria::getAtrasoMin).sum();
            int extras = lista.stream().mapToInt(ApuracaoDiaria::getHorasExtrasMin).sum();
            int faltasInjust = (int) lista.stream()
                    .filter(a -> Boolean.TRUE.equals(a.getFalta()) && !Boolean.TRUE.equals(a.getFaltaJustificada()))
                    .count();
            int faltasJust = (int) lista.stream()
                    .filter(a -> Boolean.TRUE.equals(a.getFalta()) && Boolean.TRUE.equals(a.getFaltaJustificada()))
                    .count();

            totalAtrasos += atrasos;
            totalFaltasInjust += faltasInjust;
            totalFaltasJust += faltasJust;
            totalExtras += extras;

            colaboradores.add(new IndicadorColaboradorResponse(
                    f.getId(), f.getMatricula(), f.getNome(), atrasos, faltasInjust, faltasJust, extras));
        }

        return new IndicadorEquipeResponse(
                gestor.getId(),
                gestor.getNome(),
                inicio,
                fim,
                totalAtrasos,
                totalFaltasInjust,
                totalFaltasJust,
                totalExtras,
                colaboradores
        );
    }
}
