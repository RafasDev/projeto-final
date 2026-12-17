import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService } from './api.service';
import { environment } from '../../../environments/environment';

describe('ApiService', () => {
  let service: ApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve registrar e listar marcações com parâmetros corretos', () => {
    service
      .registrarMarcacao({ funcionarioId: 1, tipo: 'ENTRADA', dispositivo: 'WEB_ANGULAR' })
      .subscribe();
    const postReq = httpMock.expectOne(`${environment.apiUrl}/marcacoes`);
    expect(postReq.request.method).toBe('POST');
    postReq.flush({ marcacao: { id: 1 }, comprovante: 'OK' });

    service.listarMarcacoes(1).subscribe();
    const getReq = httpMock.expectOne(`${environment.apiUrl}/marcacoes?funcionarioId=1`);
    expect(getReq.request.method).toBe('GET');
    getReq.flush([]);
  });

  it('deve consultar espelho de ponto com inicio e fim', () => {
    service.gerarEspelho(2, '2026-12-01', '2026-12-17').subscribe();
    const req = httpMock.expectOne(
      `${environment.apiUrl}/espelhos/2?inicio=2026-12-01&fim=2026-12-17`,
    );
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('deve listar, criar e decidir solicitações', () => {
    service.listarSolicitacoes(2, 'PENDENTE').subscribe();
    const getReq = httpMock.expectOne(
      `${environment.apiUrl}/solicitacoes?funcionarioId=2&status=PENDENTE`,
    );
    expect(getReq.request.method).toBe('GET');
    getReq.flush([]);

    service
      .decidirSolicitacao(10, { aprovada: true, comentario: 'Aprovado' })
      .subscribe();
    const postReq = httpMock.expectOne(`${environment.apiUrl}/solicitacoes/10/decisao`);
    expect(postReq.request.method).toBe('POST');
    expect(postReq.request.body).toEqual({ aprovada: true, comentario: 'Aprovado' });
    postReq.flush({});
  });

  it('deve acionar endpoints administrativos de jornadas, funcionários e usuários', () => {
    service.excluirJornada(3).subscribe();
    const delReq = httpMock.expectOne(`${environment.apiUrl}/jornadas/3`);
    expect(delReq.request.method).toBe('DELETE');
    delReq.flush(null);

    service.inativarFuncionario(4).subscribe();
    const patchFunc = httpMock.expectOne(`${environment.apiUrl}/funcionarios/4/inativar`);
    expect(patchFunc.request.method).toBe('PATCH');
    patchFunc.flush({});

    service.inativarUsuario(5).subscribe();
    const patchUser = httpMock.expectOne(`${environment.apiUrl}/usuarios/5/inativar`);
    expect(patchUser.request.method).toBe('PATCH');
    patchUser.flush({});
  });
});
