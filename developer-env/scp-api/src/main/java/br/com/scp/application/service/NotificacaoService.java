package br.com.scp.application.service;

import br.com.scp.application.dto.NotificacaoResponse;
import br.com.scp.domain.exception.ForbiddenException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Notificacao;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.model.enums.PerfilAcesso;
import br.com.scp.domain.model.enums.TipoNotificacao;
import br.com.scp.domain.repository.NotificacaoRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public NotificacaoService(
            NotificacaoRepository notificacaoRepository,
            UsuarioRepository usuarioRepository,
            Clock clock) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    public Notificacao notificar(Long destinatarioId, TipoNotificacao tipo, String mensagem) {
        Notificacao notificacao = new Notificacao(
                null,
                destinatarioId,
                tipo,
                mensagem,
                LocalDateTime.now(clock),
                Boolean.FALSE
        );
        return notificacaoRepository.save(notificacao);
    }

    public void notificarTodosRH(TipoNotificacao tipo, String mensagem) {
        List<Usuario> usuariosRh = usuarioRepository.findByPerfilAndAtivoTrue(PerfilAcesso.RH);
        for (Usuario rh : usuariosRh) {
            notificar(rh.getFuncionarioId(), tipo, mensagem);
        }
    }

    public List<NotificacaoResponse> listarDoDestinatario(Long destinatarioId, Boolean lida) {
        List<Notificacao> lista = (lida != null)
                ? notificacaoRepository.findByDestinatarioIdAndLidaOrderByCriadaEmDesc(destinatarioId, lida)
                : notificacaoRepository.findByDestinatarioIdOrderByCriadaEmDesc(destinatarioId);
        return lista.stream().map(NotificacaoResponse::fromDomain).toList();
    }

    public NotificacaoResponse marcarComoLida(Long notificacaoId, Long funcionarioLogadoId) {
        Notificacao notificacao = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificação", notificacaoId));
        if (!notificacao.getDestinatarioId().equals(funcionarioLogadoId)) {
            throw new ForbiddenException("Você só pode marcar suas próprias notificações como lidas.");
        }
        notificacao.marcarComoLida();
        return NotificacaoResponse.fromDomain(notificacaoRepository.save(notificacao));
    }
}
