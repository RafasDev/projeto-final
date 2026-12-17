import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';
import { LoginResponse } from '../models/scp.models';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve autenticar, salvar sessão no localStorage e expor perfil', () => {
    const mockRes: LoginResponse = {
      token: 'jwt-123',
      usuarioId: 3,
      funcionarioId: 3,
      login: 'mariana.costa',
      nome: 'Mariana Costa',
      perfil: 'RH',
    };

    service.login({ login: 'mariana.costa', senha: '123456' }).subscribe();
    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    req.flush(mockRes);

    expect(service.isLoggedIn()).toBe(true);
    expect(service.isRH()).toBe(true);
    expect(service.isGestorOuRH()).toBe(true);
    expect(service.getToken()).toBe('jwt-123');
    expect(localStorage.getItem('scp_session')).toContain('mariana.costa');
  });

  it('deve limpar sessão e redirecionar para /login ao sair', () => {
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    localStorage.setItem(
      'scp_session',
      JSON.stringify({
        token: 'jwt-123',
        usuarioId: 1,
        funcionarioId: 1,
        login: 'ana.souza',
        nome: 'Ana',
        perfil: 'FUNCIONARIO',
      }),
    );

    service.logout();

    expect(localStorage.getItem('scp_session')).toBeNull();
    expect(service.isLoggedIn()).toBe(false);
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });
});
