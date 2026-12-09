package br.com.scp.domain.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public class Jornada {
    private Long id;
    private String nome;
    private Integer cargaHorariaDiariaMinutos;
    private LocalTime horaEntrada;
    private LocalTime horaSaida;
    private Integer intervaloMinutos;
    private Set<DayOfWeek> diasTrabalho;

    public Jornada() {}

    public Jornada(
            Long id,
            String nome,
            Integer cargaHorariaDiariaMinutos,
            LocalTime horaEntrada,
            LocalTime horaSaida,
            Integer intervaloMinutos,
            Set<DayOfWeek> diasTrabalho) {
        this.id = id;
        this.nome = nome;
        this.cargaHorariaDiariaMinutos = cargaHorariaDiariaMinutos;
        this.horaEntrada = horaEntrada;
        this.horaSaida = horaSaida;
        this.intervaloMinutos = intervaloMinutos;
        this.diasTrabalho = diasTrabalho;
    }

    public boolean ehDiaDeTrabalho(DayOfWeek diaSemana) {
        return diasTrabalho != null && diasTrabalho.contains(diaSemana);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getCargaHorariaDiariaMinutos() { return cargaHorariaDiariaMinutos; }
    public void setCargaHorariaDiariaMinutos(Integer cargaHorariaDiariaMinutos) { this.cargaHorariaDiariaMinutos = cargaHorariaDiariaMinutos; }

    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }

    public LocalTime getHoraSaida() { return horaSaida; }
    public void setHoraSaida(LocalTime horaSaida) { this.horaSaida = horaSaida; }

    public Integer getIntervaloMinutos() { return intervaloMinutos; }
    public void setIntervaloMinutos(Integer intervaloMinutos) { this.intervaloMinutos = intervaloMinutos; }

    public Set<DayOfWeek> getDiasTrabalho() { return diasTrabalho; }
    public void setDiasTrabalho(Set<DayOfWeek> diasTrabalho) { this.diasTrabalho = diasTrabalho; }
}
