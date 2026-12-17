import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let logoutSpy: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    logoutSpy = vi.fn();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: {
            getToken: () => 'jwt-abc',
            logout: logoutSpy,
          },
        },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve adicionar cabeçalho Authorization Bearer quando houver token', () => {
    http.get('/api/marcacoes').subscribe();
    const req = httpMock.expectOne('/api/marcacoes');
    expect(req.request.headers.get('Authorization')).toBe('Bearer jwt-abc');
    req.flush([]);
  });

  it('deve acionar logout em resposta 401 fora de /auth/login', () => {
    http.get('/api/usuarios').subscribe({ error: () => undefined });
    const req = httpMock.expectOne('/api/usuarios');
    req.flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(logoutSpy).toHaveBeenCalledTimes(1);
  });

  it('não deve acionar logout em resposta 401 de /auth/login', () => {
    http.post('/api/auth/login', {}).subscribe({ error: () => undefined });
    const req = httpMock.expectOne('/api/auth/login');
    req.flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(logoutSpy).not.toHaveBeenCalled();
  });
});
