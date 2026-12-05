package br.com.scp.infrastructure.persistence.entity;

import br.com.scp.domain.model.Jornada;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "jornadas")
public class JornadaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "carga_horaria_diaria_minutos", nullable = false)
    private Integer cargaHorariaDiariaMinutos;

    @Column(name = "hora_entrada", nullable = false)
    private LocalTime horaEntrada;

    @Column(name = "hora_saida", nullable = false)
    private LocalTime horaSaida;

    @Column(name = "intervalo_minutos", nullable = false)
    private Integer intervaloMinutos;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "jornada_dias_trabalho", joinColumns = @JoinColumn(name = "jornada_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 15)
    private Set<DayOfWeek> diasTrabalho = new HashSet<>();

    public static JornadaEntity fromDomain(Jornada j) {
        JornadaEntity entity = new JornadaEntity();
        entity.id = j.getId();
        entity.nome = j.getNome();
        entity.cargaHorariaDiariaMinutos = j.getCargaHorariaDiariaMinutos();
        entity.horaEntrada = j.getHoraEntrada();
        entity.horaSaida = j.getHoraSaida();
        entity.intervaloMinutos = j.getIntervaloMinutos();
        entity.diasTrabalho = j.getDiasTrabalho() != null ? new HashSet<>(j.getDiasTrabalho()) : new HashSet<>();
        return entity;
    }

    public Jornada toDomain() {
        return new Jornada(
                id,
                nome,
                cargaHorariaDiariaMinutos,
                horaEntrada,
                horaSaida,
                intervaloMinutos,
                new HashSet<>(diasTrabalho)
        );
    }
}
