import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { EspelhoPontoResponse, FuncionarioResponse } from '../../core/models/scp.models';
import { formatarDataLocalIso } from '../../core/utils/date.utils';

@Component({
  selector: 'app-espelho',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    <div class="container">
      <div class="card">
        <h2>Espelho de Ponto</h2>
        <div class="filters">
          @if (auth.isGestorOuRH()) {
            <div class="form-group">
              <label>Colaborador</label>
              <select [(ngModel)]="funcionarioIdSelecionado">
                @for (f of funcionarios(); track f.id) {
                  <option [ngValue]="f.id">{{ f.nome }} ({{ f.matricula }})</option>
                }
              </select>
            </div>
          }

          <div class="form-group">
            <label>Data Início</label>
            <input type="date" [(ngModel)]="inicio" />
          </div>

          <div class="form-group">
            <label>Data Fim</label>
            <input type="date" [(ngModel)]="fim" />
          </div>

          <button class="btn btn-primary" (click)="consultar()" [disabled]="carregando()">
            {{ carregando() ? 'Consultando...' : 'Consultar' }}
          </button>
        </div>

        @if (erro()) {
          <div class="alert alert-error">{{ erro() }}</div>
        }
      </div>

      @if (espelho(); as esp) {
        <div class="grid-4">
          <div class="card stat">
            <span>Horas Trabalhadas</span>
            <strong>{{ esp.totalTrabalhadoFormatado }}</strong>
          </div>
          <div class="card stat">
            <span>Saldo do Período</span>
            <strong>{{ esp.saldoFormatado }}</strong>
          </div>
          <div class="card stat">
            <span>Banco de Horas (Total)</span>
            <strong>{{ formatarMinutos(esp.saldoBancoHorasMinutos) }}</strong>
          </div>
          <div class="card stat">
            <span>Faltas (Injust. / Just.)</span>
            <strong>{{ esp.totalFaltasInjustificadas }} / {{ esp.totalFaltasJustificadas }}</strong>
          </div>
        </div>

        <div class="card">
          <h3>Detalhamento Diário — {{ esp.funcionarioNome }}</h3>
          <table>
            <thead>
              <tr>
                <th>Data</th>
                <th>Situação</th>
                <th>Marcações</th>
                <th>Trabalhado</th>
                <th>Previsto</th>
                <th>Atraso</th>
                <th>Hora Extra</th>
              </tr>
            </thead>
            <tbody>
              @for (dia of esp.dias; track dia.data) {
                <tr>
                  <td>{{ dia.data | date: 'dd/MM/yyyy' }}</td>
                  <td>
                    @if (dia.minutosPrevistos === 0) {
                      <span class="badge badge-gray">Folga</span>
                    } @else if (dia.falta && dia.faltaJustificada) {
                      <span class="badge badge-yellow">Falta Justificada</span>
                    } @else if (dia.falta) {
                      <span class="badge badge-red">Falta</span>
                    } @else {
                      <span class="badge badge-green">Normal</span>
                    }
                  </td>
                  <td>
                    @if (dia.marcacoes.length === 0) {
                      <span class="muted">—</span>
                    } @else {
                      @for (m of dia.marcacoes; track m.id) {
                        <span class="badge badge-blue punch-tag">
                          {{ m.dataHora | date: 'HH:mm' }}
                        </span>
                      }
                    }
                  </td>
                  <td>{{ dia.horasTrabalhadasFormatado }}</td>
                  <td>{{ formatarMinutos(dia.minutosPrevistos) }}</td>
                  <td>{{ dia.atrasoMinutos }} min</td>
                  <td>{{ dia.horasExtrasMinutos }} min</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>
  `,
  styles: [
    `
      .filters {
        display: flex;
        flex-wrap: wrap;
        align-items: flex-end;
        gap: 14px;
      }
      .filters .form-group {
        margin-bottom: 0;
        min-width: 180px;
      }
      .stat span {
        display: block;
        font-size: 0.82rem;
        color: #64748b;
      }
      .stat strong {
        font-size: 1.5rem;
        color: #0f172a;
      }
      .punch-tag {
        margin-right: 4px;
      }
      .muted {
        color: #94a3b8;
      }
    `,
  ],
})
export class EspelhoComponent implements OnInit {
  private api = inject(ApiService);
  auth = inject(AuthService);

  funcionarios = signal<FuncionarioResponse[]>([]);
  espelho = signal<EspelhoPontoResponse | null>(null);
  carregando = signal(false);
  erro = signal('');

  funcionarioIdSelecionado = 0;
  inicio = '';
  fim = '';

  ngOnInit() {
    const hoje = new Date();
    const primeiroDia = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
    this.inicio = formatarDataLocalIso(primeiroDia);
    this.fim = formatarDataLocalIso(hoje);

    const user = this.auth.session();
    if (user) {
      this.funcionarioIdSelecionado = user.funcionarioId;
      if (this.auth.isGestorOuRH()) {
        this.api.listarFuncionarios().subscribe({
          next: (lista) => this.funcionarios.set(lista),
        });
      }
      this.consultar();
    }
  }

  consultar() {
    if (!this.funcionarioIdSelecionado || !this.inicio || !this.fim) return;
    this.carregando.set(true);
    this.erro.set('');

    this.api.gerarEspelho(this.funcionarioIdSelecionado, this.inicio, this.fim).subscribe({
      next: (res) => {
        this.espelho.set(res);
        this.carregando.set(false);
      },
      error: (err) => {
        this.erro.set(err.error?.message || 'Erro ao gerar espelho de ponto.');
        this.carregando.set(false);
      },
    });
  }

  formatarMinutos(min: number): string {
    const sinal = min < 0 ? '-' : '';
    const abs = Math.abs(min);
    const h = String(Math.floor(abs / 60)).padStart(2, '0');
    const m = String(abs % 60).padStart(2, '0');
    return `${sinal}${h}:${m}`;
  }
}
