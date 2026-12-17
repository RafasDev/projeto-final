export type PerfilAcesso = 'FUNCIONARIO' | 'GESTOR' | 'RH';
export type FormaCompensacao = 'BANCO_DE_HORAS' | 'PAGAMENTO';
export type TipoMarcacao = 'ENTRADA' | 'INICIO_INTERVALO' | 'FIM_INTERVALO' | 'SAIDA';
export type TipoSolicitacao = 'AJUSTE' | 'AUSENCIA';
export type StatusSolicitacao = 'PENDENTE' | 'APROVADA' | 'REJEITADA' | 'ENCAMINHADA_AO_RH';
export type NivelDecisao = 'GESTOR' | 'RH';

export interface LoginRequest {
  login: string;
  senha: string;
}

export interface LoginResponse {
  token: string;
  usuarioId: number;
  funcionarioId: number;
  login: string;
  nome: string;
  perfil: PerfilAcesso;
}

export interface MarcacaoRequest {
  funcionarioId: number;
  tipo: TipoMarcacao;
  dispositivo: string;
  marcacaoOriginalId?: number | null;
}

export interface MarcacaoResponse {
  id: number;
  funcionarioId: number;
  tipo: TipoMarcacao;
  dataHora: string;
  dispositivo: string;
  ajuste: boolean;
  marcacaoOriginalId?: number | null;
}

export interface MarcacaoComprovanteResponse {
  marcacao: MarcacaoResponse;
  comprovante: string;
}

export interface SolicitacaoRequest {
  funcionarioId: number;
  tipo: TipoSolicitacao;
  dataReferencia: string;
  justificativa: string;
  tipoMarcacao?: TipoMarcacao | null;
  horarioCorreto?: string | null;
  marcacaoOriginalId?: number | null;
}

export interface DecisaoResponse {
  id: number;
  solicitacaoId: number;
  decisorId: number;
  nivel: NivelDecisao;
  resultado: 'APROVADA' | 'REJEITADA' | string;
  comentario?: string;
  dataHora: string;
}

export interface SolicitacaoResponse {
  id: number;
  funcionarioId: number;
  tipo: TipoSolicitacao;
  status: StatusSolicitacao;
  nivelDecisao: NivelDecisao;
  prazoGestor?: string | null;
  dataReferencia: string;
  justificativa: string;
  tipoMarcacao?: TipoMarcacao | null;
  horarioCorreto?: string | null;
  marcacaoOriginalId?: number | null;
  marcacaoGeradaId?: number | null;
  dataSolicitacao: string;
  decisoes: DecisaoResponse[];
}

export interface DecisaoSolicitacaoRequest {
  aprovada: boolean;
  comentario: string;
}

export interface JornadaRequest {
  nome: string;
  cargaHorariaDiariaMinutos: number;
  horaEntrada: string;
  horaSaida: string;
  intervaloMinutos: number;
  diasTrabalho: string[];
}

export interface JornadaResponse extends JornadaRequest {
  id: number;
}

export interface FuncionarioRequest {
  matricula: string;
  nome: string;
  email: string;
  cargo: string;
  perfil: PerfilAcesso;
  formaCompensacao: FormaCompensacao;
  ativo: boolean;
  jornadaId: number;
  gestorId?: number | null;
}

export interface FuncionarioResponse extends FuncionarioRequest {
  id: number;
}

export interface UsuarioRequest {
  funcionarioId: number;
  login: string;
  senha: string;
  perfil: PerfilAcesso;
}

export interface UsuarioResponse {
  id: number;
  funcionarioId: number;
  login: string;
  perfil: PerfilAcesso;
  ativo: boolean;
  ultimoAcesso?: string | null;
}

export interface DiaApuradoResponse {
  data: string;
  feriado: boolean;
  falta: boolean;
  faltaJustificada: boolean;
  minutosTrabalhados: number;
  minutosPrevistos: number;
  atrasoMinutos: number;
  horasExtrasMinutos: number;
  saldoMinutos: number;
  horasTrabalhadasFormatado: string;
  marcacoes: MarcacaoResponse[];
}

export interface EspelhoPontoResponse {
  funcionarioId: number;
  funcionarioNome: string;
  inicio: string;
  fim: string;
  totalMinutosTrabalhados: number;
  totalMinutosPrevistos: number;
  totalAtrasoMinutos: number;
  totalHorasExtrasMinutos: number;
  totalFaltasInjustificadas: number;
  totalFaltasJustificadas: number;
  saldoBancoHorasMinutos: number;
  saldoTotalMinutos: number;
  totalTrabalhadoFormatado: string;
  saldoFormatado: string;
  dias: DiaApuradoResponse[];
}
