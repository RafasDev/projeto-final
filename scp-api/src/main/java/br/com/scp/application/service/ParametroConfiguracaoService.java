package br.com.scp.application.service;

import br.com.scp.application.dto.ParametroConfiguracaoRequest;
import br.com.scp.application.dto.ParametroConfiguracaoResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.ParametroConfiguracao;
import br.com.scp.domain.repository.ParametroConfiguracaoRepository;
import java.util.List;

public class ParametroConfiguracaoService {

    public static final String TOLERANCIA_POR_MARCACAO_MIN = "TOLERANCIA_POR_MARCACAO_MIN";
    public static final String TOLERANCIA_DIARIA_MIN = "TOLERANCIA_DIARIA_MIN";
    public static final String LIMITE_HORA_EXTRA_DIA_MIN = "LIMITE_HORA_EXTRA_DIA_MIN";
    public static final String PRAZO_DECISAO_GESTOR_DIAS_UTEIS = "PRAZO_DECISAO_GESTOR_DIAS_UTEIS";
    public static final String PRAZO_SOLICITACAO_GESTOR_DIAS_UTEIS = "PRAZO_SOLICITACAO_GESTOR_DIAS_UTEIS";
    public static final String VALIDADE_BANCO_HORAS_MESES = "VALIDADE_BANCO_HORAS_MESES";
    public static final String ADICIONAL_HORA_EXTRA_PERCENTUAL = "ADICIONAL_HORA_EXTRA_PERCENTUAL";
    public static final String INTERVALO_MINIMO_MIN = "INTERVALO_MINIMO_MIN";
    public static final String DESCANSO_INTERJORNADA_MIN = "DESCANSO_INTERJORNADA_MIN";
    public static final String PRAZO_FECHAMENTO_DIA_UTIL = "PRAZO_FECHAMENTO_DIA_UTIL";

    private final ParametroConfiguracaoRepository parametroRepository;
    private final AuditoriaService auditoriaService;

    public ParametroConfiguracaoService(
            ParametroConfiguracaoRepository parametroRepository,
            AuditoriaService auditoriaService) {
        this.parametroRepository = parametroRepository;
        this.auditoriaService = auditoriaService;
    }

    public int obterInteiro(String chave, int padrao) {
        return parametroRepository.findByChave(chave)
                .map(p -> {
                    try {
                        return p.valorComoInteiro();
                    } catch (NumberFormatException e) {
                        return padrao;
                    }
                })
                .orElse(padrao);
    }

    public List<ParametroConfiguracaoResponse> listar() {
        return parametroRepository.findAll().stream()
                .map(ParametroConfiguracaoResponse::fromDomain)
                .toList();
    }

    public ParametroConfiguracaoResponse buscarPorChave(String chave) {
        ParametroConfiguracao param = parametroRepository.findByChave(chave)
                .orElseThrow(() -> new ResourceNotFoundException("Parâmetro não encontrado: " + chave));
        return ParametroConfiguracaoResponse.fromDomain(param);
    }

    public ParametroConfiguracaoResponse alterar(
            String chave, ParametroConfiguracaoRequest request, Long usuarioLogadoId) {
        ParametroConfiguracao param = parametroRepository.findByChave(chave)
                .orElseThrow(() -> new ResourceNotFoundException("Parâmetro não encontrado: " + chave));
        String novoValor = request.valor().trim();
        try {
            int parsed = Integer.parseInt(novoValor);
            if (parsed < 0) {
                throw new BusinessRuleException("Valor numérico do parâmetro não pode ser negativo.");
            }
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("Valor do parâmetro deve ser um número inteiro válido.");
        }

        String valorAnterior = param.getValor();
        param.alterar(novoValor);
        if (request.descricao() != null && !request.descricao().isBlank()) {
            param.setDescricao(request.descricao().trim());
        }
        ParametroConfiguracao salvo = parametroRepository.save(param);

        auditoriaService.registrar(
                usuarioLogadoId,
                null,
                "PARAMETRO_CONFIGURACAO",
                chave,
                valorAnterior,
                novoValor,
                "Atualização de parâmetro de configuração"
        );
        return ParametroConfiguracaoResponse.fromDomain(salvo);
    }
}
