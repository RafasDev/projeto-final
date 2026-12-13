import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    @if (auth.session(); as user) {
      <header class="navbar">
        <div class="nav-inner">
          <div class="nav-left">
            <span class="brand">SCP Ponto</span>
            <nav class="links">
              <a routerLink="/ponto" routerLinkActive="active">Registrar Ponto</a>
              <a routerLink="/espelho" routerLinkActive="active">Espelho de Ponto</a>
              <a routerLink="/solicitacoes" routerLinkActive="active">Solicitações</a>
              @if (auth.isRH()) {
                <a routerLink="/admin" routerLinkActive="active">Gestão RH</a>
              }
            </nav>
          </div>
          <div class="nav-right">
            <span class="user-info">
              {{ user.nome }} <span class="badge badge-blue">{{ user.perfil }}</span>
            </span>
            <button class="btn btn-outline btn-sm" (click)="auth.logout()">Sair</button>
          </div>
        </div>
      </header>
    }
  `,
  styles: [
    `
      .navbar {
        background: #0f172a;
        color: #fff;
        padding: 0 16px;
      }
      .nav-inner {
        max-width: 1120px;
        margin: 0 auto;
        height: 60px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 16px;
      }
      .nav-left {
        display: flex;
        align-items: center;
        gap: 24px;
      }
      .brand {
        font-weight: 700;
        font-size: 1.15rem;
        letter-spacing: 0.5px;
        color: #38bdf8;
      }
      .links {
        display: flex;
        gap: 8px;
      }
      .links a {
        color: #cbd5e1;
        text-decoration: none;
        padding: 6px 12px;
        border-radius: 6px;
        font-size: 0.9rem;
        font-weight: 500;
      }
      .links a:hover,
      .links a.active {
        background: #1e293b;
        color: #fff;
      }
      .nav-right {
        display: flex;
        align-items: center;
        gap: 12px;
        font-size: 0.9rem;
      }
      .btn-sm {
        padding: 5px 10px;
        color: #e2e8f0;
        border-color: #475569;
      }
    `,
  ],
})
export class NavbarComponent {
  auth = inject(AuthService);
}
