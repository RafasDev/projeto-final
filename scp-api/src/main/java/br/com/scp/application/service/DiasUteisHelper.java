package br.com.scp.application.service;

import br.com.scp.domain.model.Feriado;
import br.com.scp.domain.repository.FeriadoRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.stream.Collectors;

final class DiasUteisHelper {

    private DiasUteisHelper() {}

    static boolean ehDiaUtil(LocalDate data, Set<LocalDate> feriados) {
        DayOfWeek dow = data.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !feriados.contains(data);
    }

    static LocalDate somarDiasUteis(LocalDate inicio, int diasUteis, FeriadoRepository feriadoRepository) {
        Set<LocalDate> feriados = feriadoRepository
                .findByDataBetween(inicio, inicio.plusDays(Math.max(15, diasUteis * 3L)))
                .stream()
                .map(Feriado::getData)
                .collect(Collectors.toSet());
        LocalDate atual = inicio;
        int contados = 0;
        while (contados < diasUteis) {
            atual = atual.plusDays(1);
            if (ehDiaUtil(atual, feriados)) {
                contados++;
            }
        }
        return atual;
    }

    static int contarDiasUteisEntre(LocalDate inicio, LocalDate fim, FeriadoRepository feriadoRepository) {
        if (!fim.isAfter(inicio)) {
            return 0;
        }
        Set<LocalDate> feriados = feriadoRepository.findByDataBetween(inicio, fim).stream()
                .map(Feriado::getData)
                .collect(Collectors.toSet());
        int count = 0;
        for (LocalDate d = inicio.plusDays(1); !d.isAfter(fim); d = d.plusDays(1)) {
            if (ehDiaUtil(d, feriados)) {
                count++;
            }
        }
        return count;
    }

    static LocalDate calcularPrazoFechamento(String periodo, int diaUtilLimite, FeriadoRepository feriadoRepository) {
        YearMonth mes = YearMonth.parse(periodo);
        LocalDate primeiroDiaMesSeguinte = mes.plusMonths(1).atDay(1);
        Set<LocalDate> feriados = feriadoRepository
                .findByDataBetween(primeiroDiaMesSeguinte, primeiroDiaMesSeguinte.plusDays(15))
                .stream()
                .map(Feriado::getData)
                .collect(Collectors.toSet());
        LocalDate atual = primeiroDiaMesSeguinte;
        int contados = 0;
        while (true) {
            if (ehDiaUtil(atual, feriados)) {
                contados++;
                if (contados >= diaUtilLimite) {
                    return atual;
                }
            }
            atual = atual.plusDays(1);
        }
    }
}
