import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="login-wrapper">
      <div class="card login-card">
        <h2>Sistema de Controle de Ponto</h2>
        <p class="subtitle">Informe suas credenciais para acessar o painel</p>

        @if (erro()) {
          <div class="alert alert-error">{{ erro() }}</div>
        }

        <form (ngSubmit)="entrar()">
          <div class="form-group">
            <label for="login">Usuário</label>
            <input
              id="login"
              name="login"
              [(ngModel)]="login"
              required
              placeholder="ex: ana.souza"
            />
          </div>

          <div class="form-group">
            <label for="senha">Senha</label>
            <input
              id="senha"
              name="senha"
              type="password"
              [(ngModel)]="senha"
              required
              placeholder="••••••"
            />
          </div>

          <button class="btn btn-primary full" type="submit" [disabled]="carregando()">
            {{ carregando() ? 'Entrando...' : 'Entrar' }}
          </button>
        </form>

        <div class="quick-access">
          <span>Acesso rápido (demonstração):</span>
          <div class="quick-btns">
            <button type="button" class="btn btn-outline" (click)="preencher('ana.souza')">
              Funcionária
            </button>
            <button type="button" class="btn btn-outline" (click)="preencher('carlos.lima')">
              Gestor
            </button>
            <button type="button" class="btn btn-outline" (click)="preencher('mariana.costa')">
              RH
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      .login-wrapper {
        min-height: 100vh;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 16px;
      }
      .login-card {
        width: 100%;
        max-width: 400px;
      }
      .subtitle {
        color: #64748b;
        font-size: 0.9rem;
        margin-bottom: 18px;
      }
      .full {
        width: 100%;
        margin-top: 6px;
      }
      .quick-access {
        margin-top: 20px;
        padding-top: 16px;
        border-top: 1px solid #e2e8f0;
        font-size: 0.82rem;
        color: #64748b;
      }
      .quick-btns {
        display: flex;
        gap: 8px;
        margin-top: 8px;
      }
      .quick-btns button {
        flex: 1;
        font-size: 0.8rem;
        padding: 6px;
      }
    `,
  ],
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  login = '';
  senha = '';
  carregando = signal(false);
  erro = signal('');

  preencher(usuario: string) {
    this.login = usuario;
    this.senha = '123456';
  }

  entrar() {
    if (!this.login || !this.senha) return;
    this.carregando.set(true);
    this.erro.set('');

    this.auth.login({ login: this.login, senha: this.senha }).subscribe({
      next: () => this.router.navigate(['/ponto']),
      error: (err) => {
        this.erro.set(err.error?.message || 'Falha ao autenticar.');
        this.carregando.set(false);
      },
    });
  }
}
