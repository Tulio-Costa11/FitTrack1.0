# Artefatos do Projeto FitTrack

Este diretório mantém os artefatos produzidos durante o desenvolvimento do projeto FitTrack. Abaixo está a descrição de cada artefato e sua localização.

## 📋 Estrutura de Artefatos

### /requisitos
Documentação de requisitos funcionais e não-funcionais do projeto:
- **Requisitos_Funcionais.md**: Lista completa de funcionalidades do sistema (autenticação, treinos, gamificação, social, notificações)
- **Requisitos_NaoFuncionais.md**: Requisitos de performance, segurança, escalabilidade e usabilidade
- **Casos_de_Uso.md**: Diagrama e descrição dos principais casos de uso do sistema

### /design
Artefatos de design e arquitetura:
- **Arquitetura_Sistema.md**: Diagrama de arquitetura MVC, camadas (Controller, DAO, Service, Routes)
- **Diagrama_Banco_Dados.md**: ER Diagram das tabelas e relacionamentos (usuarios, treinos, histórico, medalhas, amizades, notificações)
- **Wireframes_UI.md**: Mockups das principais telas (login, dashboard, perfil, treino, social, gamificação, notificações)
- **Fluxo_Autenticacao.md**: Diagrama de fluxo da autenticação (HTTP Session + localStorage)

### /banco_de_dados
Scripts e documentação do banco de dados:
- **schema.sql**: DDL completo com criação de todas as tabelas
- **dados_iniciais.sql**: DML com dados de exemplo (usuários, medalhas, exercícios)
- **Diagrama_Relacionamento.pdf**: ER Diagram visual do modelo de dados
- **Dicionario_Dados.md**: Descrição de cada coluna e constraints

### /api
Documentação de APIs e endpoints:
- **API_Especificacao.md**: Especificação completa de todos os endpoints REST
- **Endpoints_Usuarios.md**: Documentação das rotas de autenticação e perfil
- **Endpoints_Treinos.md**: Documentação das rotas de treinos e execução
- **Endpoints_Gamificacao.md**: Documentação de XP, medalhas e ranking
- **Endpoints_Social.md**: Documentação de amizades e perfis
- **Endpoints_Notificacoes.md**: Documentação de notificações
- **Exemplos_Requisicoes.json**: Exemplos de requisições e respostas

### /testes
Documentação de testes:
- **Plano_Testes.md**: Estratégia e plano de testes
- **Casos_Teste_Autenticacao.md**: Testes unitários de login/logout
- **Casos_Teste_Treinos.md**: Testes de CRUD de treinos
- **Casos_Teste_Gamificacao.md**: Testes de cálculo de XP e medalhas
- **Testes_Seguranca.md**: Testes de SQL Injection, autenticação, CORS
- **Relatório_Testes.md**: Resultado de execução dos testes

### /atas
Atas de reunião do projeto:
- **Ata_20250915_Kickoff.md**: Ata de reunião inicial de kickoff
- **Ata_20250929_Especificacao.md**: Ata de definição de requisitos
- **Ata_20251020_Desenvolvimento.md**: Ata de discussão sobre desenvolvimento
- **Ata_20251110_Gamificacao.md**: Ata sobre implementação de gamificação
- **Ata_20251125_Testes.md**: Ata de planejamento de testes
- **Ata_20251128_Final.md**: Ata de finalização do projeto

### /canvas
Canvas do modelo de negócios:
- **Business_Model_Canvas.pdf**: BMC do FitTrack (Proposta de Valor, Segmentos, Canais, Relacionamento)
- **Value_Proposition_Canvas.pdf**: Canvas de proposta de valor detalhado

### /apresentacoes
Apresentações do projeto:
- **Apresentacao_Kickoff.pptx**: Apresentação inicial do projeto
- **Apresentacao_Progresso_1.pptx**: Primeira apresentação de progresso
- **Apresentacao_Final.pptx**: Apresentação final com demonstração

### /manuais
Manuais de utilização e desenvolvimento:
- **Manual_Usuario.md**: Guia de uso para usuários finais
- **Manual_Desenvolvedor.md**: Guia para contribuintes e desenvolvimento
- **Guia_Instalacao.md**: Passo a passo para instalação local
- **Guia_Deployment.md**: Procedimentos de implantação em produção

### /relatorios
Relatórios técnicos:
- **Relatorio_Progresso_Final.pdf**: Relatório de conclusão do projeto
- **Analise_Seguranca.pdf**: Análise de vulnerabilidades e medidas de proteção
- **Relatorio_Performance.pdf**: Testes de performance e escalabilidade
- **Metricas_Codigo.pdf**: Métricas de qualidade de código (cobertura, complexidade)

## 📦 Versão e Status

**Versão**: 1.0.0  
**Data de Conclusão**: 28 de Novembro de 2025  
**Status**: Projeto Completo e Pronto para Produção

## 🎯 Resumo dos Artefatos

| Tipo | Quantidade | Descrição |
|------|-----------|-----------|
| Requisitos | 3 | Documentação de requisitos funcionais e não-funcionais |
| Design | 4 | Arquitetura, wireframes e diagramas |
| Banco de Dados | 4 | Scripts SQL e documentação |
| API | 7 | Especificações de endpoints |
| Testes | 6 | Planos e resultados de testes |
| Atas | 6 | Registros de reuniões |
| Canvas | 2 | Modelo de negócios |
| Apresentações | 3 | Slides de apresentação |
| Manuais | 4 | Guias de uso e desenvolvimento |
| Relatórios | 4 | Análises técnicas e métricas |

**Total: 43 Artefatos Documentados**