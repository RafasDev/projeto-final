import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { MarcacaoResponse, TipoMarcacao } from '../../core/models/scp.models';
import { formatarDataLocalIso } from '../../core/utils/date.utils';

@Component({
  selector: 'app-ponto',
  standalone: true,
  imports: [DatePipe],
  template: `
    <div class="container">
      <div class="card clock-card">
        <p class="today">{{ agora() | date: 'EEEE, dd/MM/yyyy' }}</p>
        <div class="clock">{{ agora() | date: 'HH:mm:ss' }}</div>

        @if (erro()) {
          <div class="alert alert-error">{{ erro() }}</div>
        }

        <div class="punch-buttons">
          <button
            class="btn btn-success"
            [disabled]="enviando() || jaBateuHoje('ENTRADA')"
            (click)="bater('ENTRADA')"
          >
            Entrada
          </button>
          <button
            class="btn btn-warning"
            [disabled]="enviando() || jaBateuHoje('INICIO_INTERVALO')"
            (click)="bater('INICIO_INTERVALO')"
          >
            Início Intervalo
          </button>
          <button
            class="btn btn-primary"
            [disabled]="enviando() || jaBateuHoje('FIM_INTERVALO')"
            (click)="bater('FIM_INTERVALO')"
          >
            Fim Intervalo
          </button>
          <button
            class="btn btn-danger"
            [disabled]="enviando() || jaBateuHoje('SAIDA')"
            (click)="bater('SAIDA')"
          >
            Saída
          </button>
        </div>
      </div>

      @if (comprovante()) {
        <div class="card receipt-card">
          <div class="receipt-header">
            <h3>Comprovante Emitido</h3>
            <button class="btn btn-outline" (click)="comprovante.set('')">Fechar</button>
          </div>
          <pre>{{ comprovante() }}</pre>
        </div>
      }

      <div class="card">
        <h3>Marcações Registradas Hoje</h3>
        @if (marcacoesHoje().length === 0) {
          <p class="empty">Nenhuma batida registrada hoje.</p>
        } @else {
          <table>
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Data e Hora</th>
                <th>Dispositivo</th>
                <th>Origem</th>
              </tr>
            </thead>
            <tbody>
              @for (m of marcacoesHoje(); track m.id) {
                <tr>
                  <td>
                    <span class="badge badge-blue">{{ formatarTipo(m.tipo) }}</span>
                  </td>
                  <td>{{ m.dataHora | date: 'dd/MM/yyyy HH:mm:ss' }}</td>
                  <td>{{ m.dispositivo }}</td>
                  <td>{{ m.ajuste ? 'Ajuste Aprovado' : 'Registro Original' }}</td>
                </tr>
              }
            </tbody>
          </table>
        }
      </div>
    </div>
  `,
  styles: [
    `
      .clock-card {
        text-align: center;
      }
      .today {
        color: #64748b;
        text-transform: capitalize;
        font-size: 1rem;
      }
      .clock {
        font-size: 3rem;
        font-weight: 700;
        color: #0f172a;
        margin: 8px 0 20px;
        font-variant-numeric: tabular-nums;
      }
      .punch-buttons {
        display: flex;
        flex-wrap: wrap;
        justify-content: center;
        gap: 12px;
      }
      .punch-buttons .btn {
        min-width: 150px;
        padding: 12px 18px;
        font-size: 0.95rem;
      }
      .receipt-card {
        background: #f8fafc;
        border: 1px dashed #94a3b8;
      }
      .receipt-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
      }
      pre {
        white-space: pre-wrap;
        font-family: monospace;
        font-size: 0.88rem;
        color: #1e293b;
      }
      .empty {
        color: #64748b;
        font-size: 0.9rem;
      }
    `,
  ],
})
export class PontoComponent implements OnInit {
  private api = inject(ApiService);
  private auth = inject(AuthService);
  private destroyRef = inject(DestroyRef);

  agora = signal(new Date());
  enviando = signal(false);
  erro = signal('');
  comprovante = signal('');
  marcacoesHoje = signal<MarcacaoResponse[]>([]);

  ngOnInit() {
    const timer = setInterval(() => this.agora.set(new Date()), 1000);
    this.destroyRef.onDestroy(() => clearInterval(timer));
    this.carregarHoje();
  }

  jaBateuHoje(tipo: TipoMarcacao): boolean {
    return this.marcacoesHoje().some((m) => m.tipo === tipo);
  }

  bater(tipo: TipoMarcacao) {
    const user = this.auth.session();
    if (!user) return;

    this.enviando.set(true);
    this.erro.set('');

    this.api
      .registrarMarcacao({
        funcionarioId: user.funcionarioId,
        tipo,
        dispositivo: 'WEB_ANGULAR',
      })
      .subscribe({
        next: (res) => {
          this.comprovante.set(res.comprovante);
          this.enviando.set(false);
          this.carregarHoje();
        },
        error: (err) => {
          this.erro.set(err.error?.message || 'Erro ao registrar marcação.');
          this.enviando.set(false);
        },
      });
  }

  carregarHoje() {
    const user = this.auth.session();
    if (!user) return;
    const hojeIso = formatarDataLocalIso();

    this.api.listarMarcacoes(user.funcionarioId).subscribe({
      next: (lista) => {
        const doDia = lista.filter((m) => m.dataHora.startsWith(hojeIso));
        this.marcacoesHoje.set(doDia);
      },
    });
  }

  formatarTipo(tipo: TipoMarcacao): string {
    const map: Record<TipoMarcacao, string> = {
      ENTRADA: 'Entrada',
      INICIO_INTERVALO: 'Início Intervalo',
      FIM_INTERVALO: 'Fim Intervalo',
      SAIDA: 'Saída',
    };
    return map[tipo];
  }
}
