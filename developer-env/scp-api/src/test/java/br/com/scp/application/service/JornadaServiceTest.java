package br.com.scp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.scp.application.dto.JornadaRequest;
import br.com.scp.application.dto.JornadaResponse;
import br.com.scp.domain.exception.BusinessRuleException;
import br.com.scp.domain.exception.ResourceNotFoundException;
import br.com.scp.domain.model.Jornada;
import br.com.scp.domain.repository.FuncionarioRepository;
import br.com.scp.domain.repository.JornadaRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JornadaServiceTest {

    @Mock
    private JornadaRepository jornadaRepository;
    @Mock
    private FuncionarioRepository funcionarioRepository;

    @InjectMocks
    private JornadaService service;

    @Test
    void deveCriarJornadaValida() {
        JornadaRequest request = criarRequest(" Comercial 8h ", LocalTime.of(8, 0), LocalTime.of(17, 0));
        when(jornadaRepository.save(any(Jornada.class))).thenAnswer(inv -> {
            Jornada j = inv.getArgument(0);
            j.setId(1L);
            return j;
        });

        JornadaResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("Comercial 8h", response.nome());
        assertEquals(480, response.cargaHorariaDiariaMinutos());
    }

    @Test
    void deveRejeitarJornadaComEntradaIgualASaida() {
        JornadaRequest request = criarRequest("Inválida", LocalTime.of(8, 0), LocalTime.of(8, 0));

        assertThrows(BusinessRuleException.class, () -> service.criar(request));
    }

    @Test
    void deveListarEBuscarPorId() {
        Jornada j = new Jornada(
                1L, "Comercial 8h", 480, LocalTime.of(8, 0), LocalTime.of(17, 0), 60,
                Set.of(DayOfWeek.MONDAY));
        when(jornadaRepository.findAll()).thenReturn(List.of(j));
        when(jornadaRepository.findById(1L)).thenReturn(Optional.of(j));
        when(jornadaRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(1, service.listar().size());
        assertEquals("Comercial 8h", service.buscarPorId(1L).nome());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarJornadaExistente() {
        Jornada existente = new Jornada(
                1L, "Antiga", 480, LocalTime.of(8, 0), LocalTime.of(17, 0), 60,
                Set.of(DayOfWeek.MONDAY));
        JornadaRequest request = criarRequest(" Atualizada ", LocalTime.of(9, 0), LocalTime.of(18, 0));

        when(jornadaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(jornadaRepository.save(any(Jornada.class))).thenAnswer(inv -> inv.getArgument(0));

        JornadaResponse response = service.atualizar(1L, request);

        assertEquals("Atualizada", response.nome());
        assertEquals(LocalTime.of(9, 0), response.horaEntrada());
        assertEquals(LocalTime.of(18, 0), response.horaSaida());
    }

    @Test
    void deveExcluirJornadaSemFuncionariosEImpedirQuandoVinculada() {
        Jornada j = new Jornada(
                1L, "Comercial 8h", 480, LocalTime.of(8, 0), LocalTime.of(17, 0), 60,
                Set.of(DayOfWeek.MONDAY));
        when(jornadaRepository.findById(1L)).thenReturn(Optional.of(j));
        when(funcionarioRepository.existsByJornadaId(1L)).thenReturn(false);

        service.excluir(1L);
        verify(jornadaRepository).deleteById(1L);

        when(funcionarioRepository.existsByJornadaId(1L)).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.excluir(1L));
    }

    private JornadaRequest criarRequest(String nome, LocalTime entrada, LocalTime saida) {
        return new JornadaRequest(
                nome, 480, entrada, saida, 60,
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY));
    }
}
