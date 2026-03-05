## FitTrack

Aplicação web para gerenciamento de treinos, evolução física e interação social entre usuários.

### Demonstração

- Vídeo: https://youtu.be/VdHLSup1DpM

### Equipe

**Alunos**

- Tiago Martins Reis
- Túlio Geraldo Costa Silva
- Gabriel Benicio Fonseca do Nascimento
- Davi Lucas

**Professores responsáveis**

- Sandro Jerônimo de Almeida
- Luciana Mara Freitas Diniz

### Funcionalidades principais

- Cadastro e autenticação de usuários
- Gestão de treinos (criação, edição e execução)
- Histórico de treinos e acompanhamento de evolução
- Gamificação com XP, níveis e medalhas
- Módulo social com amizades e notificações

### Stack utilizada

- Backend: Java + Spark
- Frontend: HTML/CSS/JavaScript
- Banco de dados: PostgreSQL
- Build: Maven

### Pré-requisitos

- Java 17+
- Maven 3.9+
- PostgreSQL ativo

### Como executar localmente

1. Clone o repositório:

  ```bash
  git clone https://github.com/Tulio-Costa11/FitTrack1.0.git
  cd FitTrack1.0
  ```

2. Ajuste as configurações de banco no projeto (usuário, senha, host e porta).

3. Configure variáveis de ambiente para integração com IA (opcional):

  - `AZURE_OPENAI_KEY`
  - `AZURE_OPENAI_ENDPOINT` (opcional, padrão do projeto)
  - `AZURE_OPENAI_DEPLOYMENT` (opcional, padrão `gpt-4o`)

4. Execute o backend:

  ```bash
  mvn clean package
  mvn exec:java
  ```

5. Acesse no navegador:

  - `http://localhost:3002/html/auth.html`

### Estrutura do projeto

- `src/main/java`: código-fonte Java (controllers, rotas, DAOs e modelos)
- `src/main/resources/public`: páginas e arquivos estáticos do frontend
- `Documentacao`: artefatos e documentação do projeto

### Status do projeto

Projeto acadêmico funcional, organizado para continuidade de desenvolvimento e evolução das funcionalidades.

