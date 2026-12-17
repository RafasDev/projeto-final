import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import {
  FuncionarioResponse,
  SolicitacaoResponse,
  TipoMarcacao,
  TipoSolicitacao,
} from '../../core/models/scp.models';
import { formatarDataLocalIso } from '../../core/utils/date.utils';

@Component({
  selector: 'app-solicitacoes',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    <div class="container">
      @if (erro()) {
        <div class="alert alert-error">{{ erro() }}</div>
      }
      @if (sucesso()) {
        <div class="alert alert-success">{{ sucesso() }}</div>
      }

      <div class="card">
        <h2>Nova Solicitação</h2>
        <form (ngSubmit)="enviar()">
          <div class="grid-2">
            <div class="form-group">
              <label>Tipo de Solicitação</label>
              <select name="tipo" [(ngModel)]="tipo">
                <option value="AJUSTE">Ajuste de Marcação</option>
                <option value="AUSENCIA">Justificativa de Ausência</option>
              </select>
            </div>

            <div class="form-group">
              <label>Data de Referência</label>
              <input type="date" name="dataReferencia" [(ngModel)]="dataReferencia" required />
            </div>

            @if (tipo === 'AJUSTE') {
              <div class="form-group">
                <label>Tipo da Batida</label>
                <select name="tipoMarcacao" [(ngModel)]="tipoMarcacao">
                  <option value="ENTRADA">Entrada</option>
                  <option value="INICIO_INTERVALO">Início Intervalo</option>
                  <option value="FIM_INTERVALO">Fim Intervalo</option>
                  <option value="SAIDA">Saída</option>
                </select>
              </div>

              <div class="form-group">
                <label>Horário Correto</label>
                <input type="time" name="horarioCorreto" [(ngModel)]="horarioCorreto" required />
              </div>
            }
          </div>

          <div class="form-group">
            <label>Justificativa</label>
            <textarea
              name="justificativa"
              rows="2"
              [(ngModel)]="justificativa"
              required
              placeholder="Descreva o motivo do ajuste ou ausência"
            ></textarea>
          </div>

          <button class="btn btn-primary" type="submit" [disabled]="enviando()">
            {{ enviando() ? 'Enviando...' : 'Registrar Solicitação' }}
          </button>
        </form>
      </div>

      <div class="card">
        <h3>Solicitações Registradas</h3>
        @if (solicitacoes().length === 0) {
          <p class="muted">Nenhuma solicitação encontrada.</p>
        } @else {
          <table>
            <thead>
              <tr>
                <th>#</th>
                @if (auth.isGestorOuRH()) {
                  <th>Colaborador</th>
                }
                <th>Tipo</th>
                <th>Data Ref.</th>
                <th>Detalhe</th>
                <th>Justificativa</th>
                <th>Alçada</th>
                <th>Status</th>
                @if (auth.isGestorOuRH()) {
                  <th>Ações</th>
                }
              </tr>
            </thead>
            <tbody>
              @for (s of solicitacoes(); track s.id) {
                <tr>
                  <td>{{ s.id }}</td>
                  @if (auth.isGestorOuRH()) {
                    <td>{{ nomeFuncionario(s.funcionarioId) }}</td>
                  }
                  <td>{{ s.tipo === 'AJUSTE' ? 'Ajuste' : 'Ausência' }}</td>
                  <td>{{ s.dataReferencia | date:'dd/MM/yyyy' }}</td>
                  <td>
                    @if (s.tipo === 'AJUSTE') {
                      {{ s.tipoMarcacao }} às {{ s.horarioCorreto }}
                    } @else {
                      Dia integral
                    }
                  </td>
                  <td>{{ s.justificativa }}</td>
                  <td><span class="badge badge-gray">{{ s.nivelDecisao }}</span></td>
                  <td>
                    <span class="badge" [class]="classeStatus(s.status)">
                      {{ formatarStatus(s.status) }}
                    </span>
                  </td>
                  @if (auth.isGestorOuRH()) {
                    <td>
                      @if (podeDecidir(s)) {
                        <div class="actions">
                          <button class="btn btn-success btn-xs" (click)="decidir(s.id, true)">Aprovar</button>
                          <button class="btn btn-danger btn-xs" (click)="decidir(s.id, false)">Rejeitar</button>
                        </div>
                      } @else {
                        <span class="muted">—</span>
                      }
                    </td>
                  }
                </tr>
              }
            </tbody>
          </table>
        }
      </div>
    </div>
  `,
  styles: [`
    .actions { display: flex; gap: 6px; }
    .btn-xs { padding: 4px 10px; font-size: 0.8rem; }
    .muted { color: #94a3b8; font-size: 0.9rem; }
  `]
})
export class SolicitacoesComponent implements OnInit {
  private api = inject(ApiService);
  auth = inject(AuthService);

  solicitacoes = signal<SolicitacaoResponse[]>([]);
  funcionarios = signal<FuncionarioResponse[]>([]);
  enviando = signal(false);
  erro = signal('');
  sucesso = signal('');

  tipo: TipoSolicitacao = 'AJUSTE';
  dataReferencia = formatarDataLocalIso();
  tipoMarcacao: TipoMarcacao = 'SAIDA';
  horarioCorreto = '17:00';
  justificativa = '';

  ngOnInit() {
    if (this.auth.isGestorOuRH()) {
      this.api.listarFuncionarios().subscribe({
        next: (lista) => this.funcionarios.set(lista)
      });
    }
    this.carregar();
  }

  carregar() {
    this.api.listarSolicitacoes().subscribe({
      next: (lista) => this.solicitacoes.set(lista),
      error: (err) => this.erro.set(err.error?.message || 'Erro ao carregar solicitações.')
    });
  }

  enviar() {
    const user = this.auth.session();
    if (!user || !this.justificativa.trim() || !this.dataReferencia) return;

    this.enviando.set(true);
    this.erro.set('');
    this.sucesso.set('');

    const horaFormatada =
      this.horarioCorreto.length === 5 ? `${this.horarioCorreto}:00` : this.horarioCorreto;

    this.api.criarSolicitacao({
      funcionarioId: user.funcionarioId,
      tipo: this.tipo,
      dataReferencia: this.dataReferencia,
      justificativa: this.justificativa.trim(),
      tipoMarcacao: this.tipo === 'AJUSTE' ? this.tipoMarcacao : null,
      horarioCorreto: this.tipo === 'AJUSTE' ? horaFormatada : null
    }).subscribe({
      next: () => {
        this.sucesso.set('Solicitação registrada com sucesso.');
        this.justificativa = '';
        this.enviando.set(false);
        this.carregar();
      },
      error: (err) => {
        this.erro.set(err.error?.message || 'Erro ao criar solicitação.');
        this.enviando.set(false);
      }
    });
  }

  decidir(id: number, aprovada: boolean) {
    const comentario = window.prompt(
      aprovada ? 'Comentário de aprovação (opcional):' : 'Motivo da rejeição:'
    );
    if (comentario === null) return;

    this.erro.set('');
    this.sucesso.set('');

    this.api.decidirSolicitacao(id, {
      aprovada,
      comentario: comentario.trim() || (aprovada ? 'Aprovado' : 'Rejeitado')
    }).subscribe({
      next: () => {
        this.sucesso.set(aprovada ? 'Solicitação aprovada.' : 'Solicitação rejeitada.');
        this.carregar();
      },
      error: (err) => this.erro.set(err.error?.message || 'Erro ao registrar decisão.')
    });
  }

  podeDecidir(s: SolicitacaoResponse): boolean {
    const user = this.auth.session();
    if (!user || s.funcionarioId === user.funcionarioId) return false;
    if (s.status !== 'PENDENTE' && s.status !== 'ENCAMINHADA_AO_RH') return false;

    if (user.perfil === 'RH') return true;
    if (user.perfil === 'GESTOR' && s.nivelDecisao === 'GESTOR') {
      const alvo = this.funcionarios().find((f) => f.id === s.funcionarioId);
      return !alvo || alvo.gestorId === user.funcionarioId;
    }
    return false;
  }

  nomeFuncionario(id: number): string {
    return this.funcionarios().find((f) => f.id === id)?.nome ?? `#${id}`;
  }

  formatarStatus(status: string): string {
    const map: Record<string, string> = {
      PENDENTE: 'Pendente',
      APROVADA: 'Aprovada',
      REJEITADA: 'Rejeitada',
      ENCAMINHADA_AO_RH: 'Encaminhada ao RH'
    };
    return map[status] ?? status;
  }

  classeStatus(status: string): string {
    if (status === 'APROVADA') return 'badge-green';
    if (status === 'REJEITADA') return 'badge-red';
    if (status === 'ENCAMINHADA_AO_RH') return 'badge-blue';
    return 'badge-yellow';
  }
}
