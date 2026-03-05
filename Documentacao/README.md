# Documentação do Projeto FitTrack

## 📋 Visão Geral

**FitTrack** é uma aplicação web completa de gerenciamento de treinos e fitness desenvolvida em Java (Spark-Java) + React, com banco de dados PostgreSQL na Azure. O sistema oferece autenticação segura com bcrypt, gamificação com XP e medalhas, histórico detalhado de treinos, sistema social com amizades, notificações em tempo real, e geração inteligente de planos de treino via IA (Azure OpenAI).

## 🎯 Principais Funcionalidades

### 1. **Autenticação e Perfil de Usuário**
- Cadastro seguro com hash bcrypt
- Login com validação de sessão HTTP + localStorage
- Edição de perfil pessoal e foto de perfil
- Gerenciamento de dados do usuário

### 2. **Gerenciamento de Treinos**
- Criar, editar e deletar planos de treino
- Registrar execução de treinos com duração, séries e repetições
- Histórico completo de treinos realizados
- Cálculo automático de XP baseado na duração do treino

### 3. **Sistema de Gamificação**
- XP automático: +50 XP por treino, +25 XP bônus para treinos >60 min
- Nivelamento progressivo (fórmula: 100 + N*50 + N²*25)
- Medalhas conquistadas ao atingir marcos de nível
- Ranking global de usuários por XP
- Revalidação automática de medalhas

### 4. **Sistema Social**
- Buscar e adicionar amigos
- Solicitar, aceitar ou rejeitar amizades
- Visualizar perfis de outros usuários
- Estatísticas de amigos

### 5. **Notificações**
- Notificações em tempo real sobre atividades
- Marcação automática de notificações como lidas ao abrir a página
- Filtro de notificações não lidas
- Gerenciamento de notificações do sistema

### 6. **IA para Geração de Treinos**
- Integração com Azure OpenAI
- Geração inteligente de planos de treino personalizados
- Sugestões de exercícios baseadas em IA

## 🏗️ Arquitetura Técnica

### Stack de Tecnologias

**Backend:**
- Java 21
- Spark-Java 2.9.4 (microframework REST)
- PostgreSQL 14+ (Azure)
- HikariCP 5.1.0 (connection pooling)
- BCrypt (segurança de senhas)
- Gson 2.10.1 (serialização JSON)
- Azure OpenAI SDK 1.0.0-beta.16 (IA)

**Frontend:**
- React 18.2.0
- Babel Standalone 7.20.15 (transpilação)
- Tailwind CSS 3.4.17 (styling)
- Font Awesome 6.4.0 (ícones)
- JavaScript ES6+

**Infraestrutura:**
- Azure PostgreSQL Database
- Porta: 3002
- CORS configurado para produção
- Sessões HTTP seguras com cookies

### Padrão de Arquitetura

```
src/main/java/
├── app/
│   ├── App.java                    # Entry point, configuração Spark
│   └── ShowCreate.java             # Utilitário DDL
├── config/
│   ├── ConnectionFactory.java      # Pool de conexões HikariCP
│   └── GsonFactory.java            # Configuração Gson
├── controller/
│   ├── UsuarioController.java      # Lógica de usuários
│   ├── TreinoController.java       # Lógica de treinos
│   ├── GamificacaoController.java  # Lógica de gamificação
│   └── ...                         # Demais controllers CRUD
├── dao/
│   ├── UsuarioDAO.java            # Acesso a dados de usuários
│   ├── TreinoDAO.java             # Acesso a dados de treinos
│   └── ...                        # Demais DAOs
├── model/
│   ├── Usuario.java
│   ├── Treino.java
│   ├── HistoricoTreino.java
│   └── ...                        # Demais modelos
├── routes/
│   ├── BaseRoutes.java            # Template CRUD genérico
│   ├── UsuarioRoutes.java         # Endpoints /usuarios
│   ├── TreinoRoutes.java          # Endpoints /treinos
│   └── ...                        # Demais rotas
└── service/
    ├── GamificationService.java   # Cálculos de XP e medalhas
    └── AzureAIService.java        # Integração com IA
```

## 🔐 Segurança

✅ **SQL Injection**: Protegido com PreparedStatements
✅ **Senhas**: Hash BCrypt com salt aleatório
✅ **Autenticação**: Sessão HTTP + localStorage com validação
✅ **CORS**: Configurado para aceitar requisições do frontend
✅ **Headers de Segurança**: Suporte a credentials em requisições

## 📦 Endpoints Principais

### Autenticação
- `POST /usuarios/login` - Fazer login
- `POST /usuarios/logout` - Fazer logout
- `GET /usuarios/me` - Dados do usuário logado

### Usuários
- `GET /usuarios` - Listar todos
- `GET /usuarios/:id` - Buscar por ID
- `POST /usuarios` - Criar novo
- `PUT /usuarios/:id` - Atualizar
- `DELETE /usuarios/:id` - Deletar

### Treinos
- `GET /treinos` - Listar treinos
- `POST /treinos` - Criar treino
- `PUT /treinos/:id` - Atualizar
- `DELETE /treinos/:id` - Deletar

### Histórico de Treinos
- `POST /historico-treinos` - Registrar execução
- `GET /historico-treinos` - Listar execuções
- `DELETE /historico-treinos/:id` - Remover execução (remove XP)

### Gamificação
- `GET /gamificacao/medalhas` - Medalhas do usuário
- `GET /gamificacao/ranking` - Ranking global
- `POST /gamificacao/atualizar` - Atualizar XP/medalhas

### Amizades
- `GET /amizades/solicitacoes` - Solicitações pendentes
- `GET /amizades/amigos` - Amigos aceitos
- `POST /amizades/solicitar` - Enviar solicitação
- `PUT /amizades/aceitar/:id` - Aceitar amizade
- `DELETE /amizades/rejeitar/:id` - Rejeitar amizade

### Notificações
- `GET /notificacoes` - Listar notificações
- `GET /notificacoes/nao-lidas` - Contar não lidas
- `PUT /notificacoes/:id` - Marcar como lida

## 🚀 Como Executar

### Pré-requisitos
- Java 21+
- Maven 3.9+
- PostgreSQL 14+ (ou Azure PostgreSQL)
- Node.js (para desenvolvimento frontend)

### Configuração

1. **Clone o repositório**
```bash
git clone https://github.com/ICEI-PUC-Minas-CC-TI/plmg-cc-ti2-2025-2-g25-fittrack
cd plmg-cc-ti2-2025-2-g25-fittrack
```

2. **Configure o banco de dados**
```bash
# Defina as variáveis de ambiente
export AZURE_PGHOST=puc.postgres.database.azure.com
export AZURE_PGPORT=5432
export AZURE_PGDB=proyecto
export AZURE_PGUSER=adm
export AZURE_PGPASSWORD=sua_senha
export AZURE_PGSSL=true
```

3. **Compile o projeto**
```bash
mvn clean compile
```

4. **Execute a aplicação**
```bash
mvn clean install
java -jar target/plmg-cc-ti2-2025-2-g25-fittrack-1.0-SNAPSHOT.jar
```

5. **Acesse no navegador**
```
http://localhost:3002/html/auth.html
```

## 📊 Modelo de Dados Principais

### Tabelas Principais
- `usuarios` - Dados de usuários
- `treinos` - Planos de treino
- `historico_treinos` - Execução de treinos
- `medalhas` - Definição de medalhas
- `usuario_medalhas` - Medalhas conquistadas
- `amizades` - Relações de amizade
- `notificacoes` - Notificações do sistema
- `ranking` - Ranking de usuários

## 🎓 Equipe

**Alunos:**
- Tiago Martins Reis
- Túlio Geraldo Costa Silva
- Gabriel Benicio Fonseca do Nascimento
- Davi Lucas

**Professores:**
- Sandro Jerônimo de Almeida
- Luciana Mara Freitas Diniz



