import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import {
  DecisaoSolicitacaoRequest,
  EspelhoPontoResponse,
  FuncionarioRequest,
  FuncionarioResponse,
  JornadaRequest,
  JornadaResponse,
  MarcacaoComprovanteResponse,
  MarcacaoRequest,
  MarcacaoResponse,
  SolicitacaoRequest,
  SolicitacaoResponse,
  StatusSolicitacao,
  UsuarioRequest,
  UsuarioResponse,
} from '../models/scp.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiUrl;

  // Marcações
  registrarMarcacao(req: MarcacaoRequest) {
    return this.http.post<MarcacaoComprovanteResponse>(`${this.base}/marcacoes`, req);
  }

  listarMarcacoes(funcionarioId?: number) {
    let params = new HttpParams();
    if (funcionarioId != null) params = params.set('funcionarioId', funcionarioId);
    return this.http.get<MarcacaoResponse[]>(`${this.base}/marcacoes`, { params });
  }

  // Espelho de Ponto
  gerarEspelho(funcionarioId: number, inicio: string, fim: string) {
    const params = new HttpParams().set('inicio', inicio).set('fim', fim);
    return this.http.get<EspelhoPontoResponse>(`${this.base}/espelhos/${funcionarioId}`, {
      params,
    });
  }

  // Solicitações
  listarSolicitacoes(funcionarioId?: number, status?: StatusSolicitacao) {
    let params = new HttpParams();
    if (funcionarioId != null) params = params.set('funcionarioId', funcionarioId);
    if (status) params = params.set('status', status);
    return this.http.get<SolicitacaoResponse[]>(`${this.base}/solicitacoes`, { params });
  }

  criarSolicitacao(req: SolicitacaoRequest) {
    return this.http.post<SolicitacaoResponse>(`${this.base}/solicitacoes`, req);
  }

  decidirSolicitacao(id: number, req: DecisaoSolicitacaoRequest) {
    return this.http.post<SolicitacaoResponse>(`${this.base}/solicitacoes/${id}/decisao`, req);
  }

  // Jornadas (RH)
  listarJornadas() {
    return this.http.get<JornadaResponse[]>(`${this.base}/jornadas`);
  }

  criarJornada(req: JornadaRequest) {
    return this.http.post<JornadaResponse>(`${this.base}/jornadas`, req);
  }

  excluirJornada(id: number) {
    return this.http.delete<void>(`${this.base}/jornadas/${id}`);
  }

  // Funcionários (RH)
  listarFuncionarios() {
    return this.http.get<FuncionarioResponse[]>(`${this.base}/funcionarios`);
  }

  criarFuncionario(req: FuncionarioRequest) {
    return this.http.post<FuncionarioResponse>(`${this.base}/funcionarios`, req);
  }

  inativarFuncionario(id: number) {
    return this.http.patch<FuncionarioResponse>(`${this.base}/funcionarios/${id}/inativar`, {});
  }

  // Usuários (RH)
  listarUsuarios() {
    return this.http.get<UsuarioResponse[]>(`${this.base}/usuarios`);
  }

  criarUsuario(req: UsuarioRequest) {
    return this.http.post<UsuarioResponse>(`${this.base}/usuarios`, req);
  }

  inativarUsuario(id: number) {
    return this.http.patch<UsuarioResponse>(`${this.base}/usuarios/${id}/inativar`, {});
  }
}
