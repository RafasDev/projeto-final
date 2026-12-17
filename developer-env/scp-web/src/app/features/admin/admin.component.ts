import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import {
  FormaCompensacao,
  FuncionarioResponse,
  JornadaResponse,
  PerfilAcesso,
  UsuarioResponse,
} from '../../core/models/scp.models';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <div class="tabs">
        <button class="tab" [class.active]="aba() === 'JORNADAS'" (click)="aba.set('JORNADAS')">
          Jornadas ({{ jornadas().length }})
        </button>
        <button
          class="tab"
          [class.active]="aba() === 'FUNCIONARIOS'"
          (click)="aba.set('FUNCIONARIOS')"
        >
          Funcionários ({{ funcionarios().length }})
        </button>
        <button class="tab" [class.active]="aba() === 'USUARIOS'" (click)="aba.set('USUARIOS')">
          Usuários ({{ usuarios().length }})
        </button>
      </div>

      @if (erro()) {
        <div class="alert alert-error">{{ erro() }}</div>
      }
      @if (sucesso()) {
        <div class="alert alert-success">{{ sucesso() }}</div>
      }

      @if (aba() === 'JORNADAS') {
        <div class="card">
          <h3>Nova Jornada de Trabalho</h3>
          <form (ngSubmit)="salvarJornada()">
            <div class="grid-4">
              <div class="form-group">
                <label>Nome</label>
                <input
                  name="nomeJornada"
                  [(ngModel)]="jornadaForm.nome"
                  required
                  placeholder="Ex: Comercial 8h"
                />
              </div>
              <div class="form-group">
                <label>Carga Diária (min)</label>
                <input
                  type="number"
                  name="carga"
                  [(ngModel)]="jornadaForm.cargaHorariaDiariaMinutos"
                  required
                />
              </div>
              <div class="form-group">
                <label>Entrada</label>
                <input type="time" name="entrada" [(ngModel)]="jornadaForm.horaEntrada" required />
              </div>
              <div class="form-group">
                <label>Saída</label>
                <input type="time" name="saida" [(ngModel)]="jornadaForm.horaSaida" required />
              </div>
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label>Intervalo (min)</label>
                <input
                  type="number"
                  name="intervalo"
                  [(ngModel)]="jornadaForm.intervaloMinutos"
                  required
                />
              </div>
              <div class="form-group">
                <label>Dias de Trabalho</label>
                <div class="days-row">
                  @for (d of diasSemana; track d.valor) {
                    <label class="day-check">
                      <input
                        type="checkbox"
                        [checked]="jornadaForm.diasTrabalho.includes(d.valor)"
                        (change)="alternarDia(d.valor)"
                      />
                      {{ d.label }}
                    </label>
                  }
                </div>
              </div>
            </div>

            <button class="btn btn-primary" type="submit">Cadastrar Jornada</button>
          </form>
        </div>

        <div class="card">
          <h3>Jornadas Cadastradas</h3>
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Horário</th>
                <th>Carga / Intervalo</th>
                <th>Dias</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              @for (j of jornadas(); track j.id) {
                <tr>
                  <td>{{ j.id }}</td>
                  <td>{{ j.nome }}</td>
                  <td>{{ j.horaEntrada }} às {{ j.horaSaida }}</td>
                  <td>{{ j.cargaHorariaDiariaMinutos }} min ({{ j.intervaloMinutos }} min int.)</td>
                  <td>{{ j.diasTrabalho.length }} dias/sem</td>
                  <td>
                    <button class="btn btn-danger btn-xs" (click)="excluirJornada(j.id)">
                      Excluir
                    </button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (aba() === 'FUNCIONARIOS') {
        <div class="card">
          <h3>Novo Funcionário</h3>
          <form (ngSubmit)="salvarFuncionario()">
            <div class="grid-4">
              <div class="form-group">
                <label>Matrícula</label>
                <input
                  name="matricula"
                  [(ngModel)]="funcForm.matricula"
                  required
                  placeholder="MAT-004"
                />
              </div>
              <div class="form-group">
                <label>Nome Completo</label>
                <input name="nomeFunc" [(ngModel)]="funcForm.nome" required />
              </div>
              <div class="form-group">
                <label>E-mail</label>
                <input type="email" name="email" [(ngModel)]="funcForm.email" required />
              </div>
              <div class="form-group">
                <label>Cargo</label>
                <input name="cargo" [(ngModel)]="funcForm.cargo" required />
              </div>
            </div>

            <div class="grid-4">
              <div class="form-group">
                <label>Perfil</label>
                <select name="perfilFunc" [(ngModel)]="funcForm.perfil">
                  <option value="FUNCIONARIO">Funcionário</option>
                  <option value="GESTOR">Gestor</option>
                  <option value="RH">RH</option>
                </select>
              </div>
              <div class="form-group">
                <label>Compensação</label>
                <select name="compensacao" [(ngModel)]="funcForm.formaCompensacao">
                  <option value="BANCO_DE_HORAS">Banco de Horas</option>
                  <option value="PAGAMENTO">Pagamento</option>
                </select>
              </div>
              <div class="form-group">
                <label>Jornada</label>
                <select name="jornadaId" [(ngModel)]="funcForm.jornadaId" required>
                  @for (j of jornadas(); track j.id) {
                    <option [ngValue]="j.id">{{ j.nome }}</option>
                  }
                </select>
              </div>
              <div class="form-group">
                <label>Gestor Responsável</label>
                <select name="gestorId" [(ngModel)]="funcForm.gestorId">
                  <option [ngValue]="null">Nenhum</option>
                  @for (g of gestoresDisponiveis(); track g.id) {
                    <option [ngValue]="g.id">{{ g.nome }}</option>
                  }
                </select>
              </div>
            </div>

            <button class="btn btn-primary" type="submit">Cadastrar Funcionário</button>
          </form>
        </div>

        <div class="card">
          <h3>Funcionários Cadastrados</h3>
          <table>
            <thead>
              <tr>
                <th>Matrícula</th>
                <th>Nome</th>
                <th>Cargo</th>
                <th>Perfil</th>
                <th>Status</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              @for (f of funcionarios(); track f.id) {
                <tr>
                  <td>{{ f.matricula }}</td>
                  <td>{{ f.nome }}</td>
                  <td>{{ f.cargo }}</td>
                  <td>
                    <span class="badge badge-blue">{{ f.perfil }}</span>
                  </td>
                  <td>
                    <span class="badge" [class]="f.ativo ? 'badge-green' : 'badge-red'">
                      {{ f.ativo ? 'Ativo' : 'Inativo' }}
                    </span>
                  </td>
                  <td>
                    @if (f.ativo && f.id !== auth.session()?.funcionarioId) {
                      <button class="btn btn-danger btn-xs" (click)="inativarFuncionario(f.id)">
                        Inativar
                      </button>
                    } @else if (f.id === auth.session()?.funcionarioId) {
                      <span class="muted">Conta atual</span>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (aba() === 'USUARIOS') {
        <div class="card">
          <h3>Criar Acesso de Usuário</h3>
          <form (ngSubmit)="salvarUsuario()">
            <div class="grid-4">
              <div class="form-group">
                <label>Funcionário</label>
                <select
                  name="usuarioFuncId"
                  [(ngModel)]="usuarioForm.funcionarioId"
                  (ngModelChange)="aoSelecionarFuncionario($event)"
                  required
                >
                  <option [ngValue]="0" disabled>Selecione...</option>
                  @for (f of funcionariosSemUsuario(); track f.id) {
                    <option [ngValue]="f.id">{{ f.nome }} ({{ f.matricula }})</option>
                  }
                </select>
              </div>
              <div class="form-group">
                <label>Login</label>
                <input
                  name="loginUser"
                  [(ngModel)]="usuarioForm.login"
                  required
                  placeholder="nome.sobrenome"
                />
              </div>
              <div class="form-group">
                <label>Senha Inicial</label>
                <input type="password" name="senhaUser" [(ngModel)]="usuarioForm.senha" required />
              </div>
              <div class="form-group">
                <label>Perfil de Acesso</label>
                <select name="perfilUser" [(ngModel)]="usuarioForm.perfil">
                  <option value="FUNCIONARIO">Funcionário</option>
                  <option value="GESTOR">Gestor</option>
                  <option value="RH">RH</option>
                </select>
              </div>
            </div>

            <button class="btn btn-primary" type="submit" [disabled]="!usuarioForm.funcionarioId">
              Criar Usuário
            </button>
          </form>
        </div>

        <div class="card">
          <h3>Usuários do Sistema</h3>
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Login</th>
                <th>Funcionário</th>
                <th>Perfil</th>
                <th>Status</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              @for (u of usuarios(); track u.id) {
                <tr>
                  <td>{{ u.id }}</td>
                  <td>{{ u.login }}</td>
                  <td>{{ nomeFuncionario(u.funcionarioId) }}</td>
                  <td>
                    <span class="badge badge-blue">{{ u.perfil }}</span>
                  </td>
                  <td>
                    <span class="badge" [class]="u.ativo ? 'badge-green' : 'badge-red'">
                      {{ u.ativo ? 'Ativo' : 'Inativo' }}
                    </span>
                  </td>
                  <td>
                    @if (u.ativo && u.id !== auth.session()?.usuarioId) {
                      <button class="btn btn-danger btn-xs" (click)="inativarUsuario(u.id)">
                        Inativar
                      </button>
                    } @else if (u.id === auth.session()?.usuarioId) {
                      <span class="muted">Conta atual</span>
                    }
                  </td>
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
      .tabs {
        display: flex;
        gap: 8px;
        margin-bottom: 18px;
      }
      .tab {
        padding: 10px 18px;
        border: 1px solid #cbd5e1;
        background: #fff;
        border-radius: 8px;
        font-weight: 600;
        cursor: pointer;
        color: #475569;
      }
      .tab.active {
        background: #2563eb;
        color: #fff;
        border-color: #2563eb;
      }
      .days-row {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
        padding-top: 6px;
      }
      .day-check {
        display: flex;
        align-items: center;
        gap: 4px;
        font-weight: 400;
        font-size: 0.85rem;
      }
      .btn-xs {
        padding: 4px 10px;
        font-size: 0.8rem;
      }
    `,
  ],
})
export class AdminComponent implements OnInit {
  private readonly api = inject(ApiService);
  auth = inject(AuthService);
  aba = signal<'JORNADAS' | 'FUNCIONARIOS' | 'USUARIOS'>('FUNCIONARIOS');
  jornadas = signal<JornadaResponse[]>([]);
  funcionarios = signal<FuncionarioResponse[]>([]);
  usuarios = signal<UsuarioResponse[]>([]);
  erro = signal('');
  sucesso = signal('');

  diasSemana = [
    { valor: 'MONDAY', label: 'Seg' },
    { valor: 'TUESDAY', label: 'Ter' },
    { valor: 'WEDNESDAY', label: 'Qua' },
    { valor: 'THURSDAY', label: 'Qui' },
    { valor: 'FRIDAY', label: 'Sex' },
    { valor: 'SATURDAY', label: 'Sáb' },
    { valor: 'SUNDAY', label: 'Dom' },
  ];

  jornadaForm = {
    nome: '',
    cargaHorariaDiariaMinutos: 480,
    horaEntrada: '08:00',
    horaSaida: '17:00',
    intervaloMinutos: 60,
    diasTrabalho: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
  };

  funcForm: {
    matricula: string;
    nome: string;
    email: string;
    cargo: string;
    perfil: PerfilAcesso;
    formaCompensacao: FormaCompensacao;
    jornadaId: number;
    gestorId: number | null;
  } = {
    matricula: '',
    nome: '',
    email: '',
    cargo: '',
    perfil: 'FUNCIONARIO',
    formaCompensacao: 'BANCO_DE_HORAS',
    jornadaId: 1,
    gestorId: null,
  };

  usuarioForm: {
    funcionarioId: number;
    login: string;
    senha: string;
    perfil: PerfilAcesso;
  } = {
    funcionarioId: 0,
    login: '',
    senha: '',
    perfil: 'FUNCIONARIO',
  };

  ngOnInit() {
    this.carregarTudo();
  }

  carregarTudo() {
    this.api.listarJornadas().subscribe({
      next: (lista) => {
        this.jornadas.set(lista);
        if (lista.length > 0 && !lista.some((j) => j.id === this.funcForm.jornadaId)) {
          this.funcForm.jornadaId = lista[0].id;
        }
      },
    });
    this.api.listarFuncionarios().subscribe({
      next: (lista) => this.funcionarios.set(lista),
    });
    this.api.listarUsuarios().subscribe({
      next: (lista) => this.usuarios.set(lista),
    });
  }

  alternarDia(dia: string) {
    const idx = this.jornadaForm.diasTrabalho.indexOf(dia);
    if (idx >= 0) {
      this.jornadaForm.diasTrabalho.splice(idx, 1);
    } else {
      this.jornadaForm.diasTrabalho.push(dia);
    }
  }

  salvarJornada() {
    this.limparAlertas();
    const entrada =
      this.jornadaForm.horaEntrada.length === 5
        ? `${this.jornadaForm.horaEntrada}:00`
        : this.jornadaForm.horaEntrada;
    const saida =
      this.jornadaForm.horaSaida.length === 5
        ? `${this.jornadaForm.horaSaida}:00`
        : this.jornadaForm.horaSaida;

    this.api
      .criarJornada({
        ...this.jornadaForm,
        horaEntrada: entrada,
        horaSaida: saida,
      })
      .subscribe({
        next: () => {
          this.sucesso.set('Jornada cadastrada.');
          this.jornadaForm.nome = '';
          this.carregarTudo();
        },
        error: (err) => this.erro.set(err.error?.message || 'Erro ao criar jornada.'),
      });
  }

  excluirJornada(id: number) {
    this.limparAlertas();
    this.api.excluirJornada(id).subscribe({
      next: () => {
        this.sucesso.set('Jornada excluída.');
        this.carregarTudo();
      },
      error: (err) => this.erro.set(err.error?.message || 'Erro ao excluir jornada.'),
    });
  }

  salvarFuncionario() {
    this.limparAlertas();
    this.api
      .criarFuncionario({
        ...this.funcForm,
        ativo: true,
      })
      .subscribe({
        next: () => {
          this.sucesso.set('Funcionário cadastrado.');
          this.funcForm.matricula = '';
          this.funcForm.nome = '';
          this.funcForm.email = '';
          this.funcForm.cargo = '';
          this.carregarTudo();
        },
        error: (err) => this.erro.set(err.error?.message || 'Erro ao cadastrar funcionário.'),
      });
  }

  inativarFuncionario(id: number) {
    this.limparAlertas();
    this.api.inativarFuncionario(id).subscribe({
      next: () => {
        this.sucesso.set('Funcionário inativado.');
        this.carregarTudo();
      },
      error: (err) => this.erro.set(err.error?.message || 'Erro ao inativar funcionário.'),
    });
  }

  aoSelecionarFuncionario(funcId: number) {
    const func = this.funcionarios().find((f) => f.id === funcId);
    if (func) {
      this.usuarioForm.perfil = func.perfil;
    }
  }

  salvarUsuario() {
    this.limparAlertas();
    this.api.criarUsuario(this.usuarioForm).subscribe({
      next: () => {
        this.sucesso.set('Usuário criado com sucesso.');
        this.usuarioForm = { funcionarioId: 0, login: '', senha: '', perfil: 'FUNCIONARIO' };
        this.carregarTudo();
      },
      error: (err) => this.erro.set(err.error?.message || 'Erro ao criar usuário.'),
    });
  }

  inativarUsuario(id: number) {
    this.limparAlertas();
    this.api.inativarUsuario(id).subscribe({
      next: () => {
        this.sucesso.set('Usuário inativado.');
        this.carregarTudo();
      },
      error: (err) => this.erro.set(err.error?.message || 'Erro ao inativar usuário.'),
    });
  }

  gestoresDisponiveis(): FuncionarioResponse[] {
    return this.funcionarios().filter(
      (f) => f.ativo && (f.perfil === 'GESTOR' || f.perfil === 'RH'),
    );
  }

  funcionariosSemUsuario(): FuncionarioResponse[] {
    const idsComUsuario = new Set(this.usuarios().map((u) => u.funcionarioId));
    return this.funcionarios().filter((f) => f.ativo && !idsComUsuario.has(f.id));
  }

  nomeFuncionario(id: number): string {
    return this.funcionarios().find((f) => f.id === id)?.nome ?? `#${id}`;
  }

  private limparAlertas() {
    this.erro.set('');
    this.sucesso.set('');
  }
}
