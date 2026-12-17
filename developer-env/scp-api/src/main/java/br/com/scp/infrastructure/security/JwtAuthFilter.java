package br.com.scp.infrastructure.security;

import br.com.scp.application.port.TokenProvider;
import br.com.scp.domain.exception.UnauthorizedException;
import br.com.scp.domain.model.Funcionario;
import br.com.scp.domain.model.Usuario;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.UsuarioRepository;
import br.com.scp.presentation.handler.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider;
    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public JwtAuthFilter(
            TokenProvider tokenProvider,
            UsuarioRepository usuarioRepository,
            FuncionarioRepository funcionarioRepository,
            ObjectMapper objectMapper,
            Clock clock) {
        this.tokenProvider = tokenProvider;
        this.usuarioRepository = usuarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return path.equals("/api/auth/login")
                || !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (header == null || !header.startsWith("Bearer ")) {
                throw new UnauthorizedException("Cabeçalho Authorization Bearer ausente.");
            }
            String token = header.substring(7).trim();
            TokenProvider.TokenClaims claims = tokenProvider.parseAndValidate(token);

            Usuario usuario = usuarioRepository.findById(claims.usuarioId())
                    .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado."));
            if (!Boolean.TRUE.equals(usuario.getAtivo())) {
                throw new UnauthorizedException("Usuário inativo.");
            }
            Funcionario funcionario = funcionarioRepository.findById(usuario.getFuncionarioId())
                    .orElseThrow(() -> new UnauthorizedException("Funcionário vinculado não encontrado."));
            if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
                throw new UnauthorizedException("Funcionário inativo.");
            }

            AuthenticatedUser authUser = new AuthenticatedUser(
                    usuario.getId(), usuario.getFuncionarioId(), usuario.getLogin(), usuario.getPerfil());
            AuthContextHolder.set(authUser);
            filterChain.doFilter(request, response);
        } catch (UnauthorizedException ex) {
            writeUnauthorized(response, request.getRequestURI(), ex.getMessage());
        } finally {
            AuthContextHolder.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String path, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ApiErrorResponse error = new ApiErrorResponse(
                LocalDateTime.now(clock),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                message,
                path,
                List.of());
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }
}
