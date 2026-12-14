# SCP — Sistema de Controle de Ponto

Aplicação fullstack para gestão de jornada de trabalho, registro de ponto eletrônico, apuração de espelho mensal e fluxo de aprovação de ajustes e ausências.

---

## Tecnologias Utilizadas

* **Backend (`scp-api`):** Java 21, Spring Boot 3.3.5, Spring Data JPA, Springdoc OpenAPI (Swagger)
* **Frontend (`scp-web`):** Angular (Standalone Components, Signals, Reactive/Template Forms), Nginx
* **Banco de Dados e Infraestrutura:** PostgreSQL 16, Docker, Docker Compose

---

## Arquitetura do Projeto

O sistema é dividido em dois serviços principais orquestrados via Docker Compose, aplicando **Clean Architecture** no backend para isolar as regras de negócio de detalhes de infraestrutura e persistência:

```text
scp/
├── docker-compose.yml          # Orquestração do PostgreSQL, API e Frontend
├── scp-api/                    # Backend Spring Boot
│   └── src/main/java/br/com/scp/
│       ├── domain/             # Entidades puras, enums, exceções e interfaces de repositório
│       ├── application/        # Casos de uso (services), DTOs e portas (JWT/Hash)
│       ├── infrastructure/     # Persistência JPA, filtros de segurança, BeanConfig e seed
│       └── presentation/       # 7 Controllers REST e tratamento global de exceções
└── scp-web/                    # Frontend Angular (SPA)
    └── src/app/
        ├── core/               # Models, serviços HTTP, interceptor JWT e route guards
        ├── shared/             # Barra de navegação dinâmica por perfil
        └── features/           # 5 telas: Login, Ponto, Espelho, Solicitações e Gestão RH
Funcionalidades e Regras de NegócioControle de Acesso por Perfil (RBAC): Autenticação via token JWT com três perfis distintos (FUNCIONARIO, GESTOR e RH).Registro de Ponto e Comprovante: Batidas de ENTRADA, INICIO_INTERVALO, FIM_INTERVALO e SAIDA com emissão imediata de comprovante. O sistema bloqueia o registro duplicado de um mesmo tipo de batida no mesmo dia.Apuração Diária e Banco de Horas: Cálculo automático de horas trabalhadas, atrasos, faltas e horas extras com regra de tolerância (5 minutos por marcação e 10 minutos diários) e crédito automático no banco de horas.Fluxo de Solicitações em Duas Alçadas: Colaboradores podem solicitar ajustes de marcação ou justificar ausências. O Gestor da equipe avalia primeiro; caso rejeite, a solicitação é encaminhada automaticamente para reavaliação do RH (ENCAMINHADA_AO_RH), impedindo autoaprovação.Gestão Administrativa (RH): Cadastro de jornadas de trabalho, funcionários e credenciais de acesso, com inativação lógica para preservar o histórico de pontos e bloqueio contra auto-inativação da própria conta.Como Executar1. Via Docker Compose (Recomendado)Com o Docker em execução, rode o comando abaixo na pasta raiz do projeto:Bashdocker compose up --build
Após a inicialização dos containers, acesse:Aplicação Web (Angular): http://localhost:4200Documentação da API (Swagger UI): http://localhost:8080/swagger-ui.html(Para reiniciar o banco de dados do zero com a carga inicial, execute docker compose down -v antes de subir novamente).2. Execução Local e Testes AutomatizadosBackend (scp-api):Bashcd scp-api
mvn clean test          # Executa os testes unitários e de integração
mvn spring-boot:run     # Sobe a API na porta 8080 (requer PostgreSQL ativo)
Frontend (scp-web):Bashcd scp-web
npm install
ng serve                # Sobe o servidor de desenvolvimento em http://localhost:4200
Credenciais de DemonstraçãoNa primeira inicialização, o sistema cria automaticamente uma jornada padrão (Comercial 8h, 08:00 às 17:00) e três usuários de teste:PerfilLoginSenhaPermissõesFuncionárioana.souza123456Registrar ponto, consultar próprio espelho e abrir solicitaçõesGestorcarlos.lima123456Funções de funcionário + consultar espelho e aprovar/rejeitar pedidos da equipeRHmariana.costa123456Acesso total, decisão final de solicitações e gestão de jornadas, funcionários e usuáriosPrincipais Endpoints da APIGrupoRota BaseDescriçãoAutenticação/api/authLogin e redefinição de senhaMarcações/api/marcacoesRegistro de batidas de ponto e emissão de comprovanteEspelho de Ponto/api/espelhosConsulta consolidada de horas trabalhadas, saldo e ocorrências por períodoSolicitações/api/solicitacoesAbertura e decisão (aprovação/rejeição) de ajustes e ausênciasJornadas/api/jornadasCadastro e listagem de escalas e horários de trabalhoFuncionários/api/funcionariosCadastro, consulta e inativação de colaboradoresUsuários/api/usuariosGestão de logins e perfis de acesso ao sistema
