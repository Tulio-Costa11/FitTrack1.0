================= SCHEMA ATUAL (DDL aproximado) =================

CREATE TABLE public."amizade" (
                                  "id_amizade" integer NOT NULL DEFAULT nextval('amizade_id_amizade_seq'::regclass),
                                  "id_usuario1" integer NOT NULL,
                                  "id_usuario2" integer NOT NULL,
                                  "status" varchar(20) DEFAULT 'ativa'::character varying,
                                  "data_solicitacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT "amizade_pkey" PRIMARY KEY ("id_amizade"),
                                  CONSTRAINT "amizade_id_usuario1_fkey" FOREIGN KEY ("id_usuario1") REFERENCES public."usuarios" ("id"),
                                  CONSTRAINT "amizade_id_usuario2_fkey" FOREIGN KEY ("id_usuario2") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."exercicio" (
                                    "id_exercicio" integer NOT NULL DEFAULT nextval('exercicio_id_exercicio_seq'::regclass),
                                    "nome" varchar(255) NOT NULL,
                                    "descricao" text,
                                    "grupo_muscular" varchar(100),
                                    "nivel" varchar(50),
                                    "data_criacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                    CONSTRAINT "exercicio_pkey" PRIMARY KEY ("id_exercicio")
);

CREATE TABLE public."historico_treino" (
                                           "id_historico" integer NOT NULL DEFAULT nextval('historico_treino_id_historico_seq'::regclass),
                                           "id_usuario" integer NOT NULL,
                                           "id_treino" integer,
                                           "data_execucao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                           "duracao" integer,
                                           "observacoes" text,
                                           CONSTRAINT "historico_treino_pkey" PRIMARY KEY ("id_historico"),
                                           CONSTRAINT "historico_treino_id_treino_fkey" FOREIGN KEY ("id_treino") REFERENCES public."treino" ("id_treino"),
                                           CONSTRAINT "historico_treino_id_usuario_fkey" FOREIGN KEY ("id_usuario") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."medalhas" (
                                   "id" integer NOT NULL DEFAULT nextval('medalhas_id_seq'::regclass),
                                   "nome" varchar(255) NOT NULL,
                                   "descricao" text,
                                   "icone" varchar(255),
                                   "pontos" integer DEFAULT 0,
                                   "created_at" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                   "xp_valor" integer DEFAULT 0,
                                   CONSTRAINT "medalhas_pkey" PRIMARY KEY ("id")
);

CREATE TABLE public."medidas" (
                                  "id" integer NOT NULL DEFAULT nextval('medidas_id_seq'::regclass),
                                  "id_usuario" integer NOT NULL,
                                  "peso" numeric(10,2),
                                  "imc" numeric(10,2),
                                  "cintura" numeric(10,2),
                                  "peito" numeric(10,2),
                                  "biceps" numeric(10,2),
                                  "data_registro" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                  "created_at" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT "medidas_pkey" PRIMARY KEY ("id"),
                                  CONSTRAINT "medidas_id_usuario_fkey" FOREIGN KEY ("id_usuario") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."notificacoes" (
                                       "id_notificacao" integer NOT NULL DEFAULT nextval('notificacoes_id_notificacao_seq'::regclass),
                                       "id_usuario" integer NOT NULL,
                                       "id_remetente" integer,
                                       "tipo" varchar(50),
                                       "mensagem" text,
                                       "lida" boolean DEFAULT false,
                                       "data_criacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                       CONSTRAINT "notificacoes_pkey" PRIMARY KEY ("id_notificacao"),
                                       CONSTRAINT "fk_notif_remetente" FOREIGN KEY ("id_remetente") REFERENCES public."usuarios" ("id"),
                                       CONSTRAINT "fk_notif_usuario" FOREIGN KEY ("id_usuario") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."treino" (
                                 "id_treino" integer NOT NULL DEFAULT nextval('treino_id_treino_seq'::regclass),
                                 "id_usuario" integer NOT NULL,
                                 "nome" varchar(255) NOT NULL,
                                 "objetivo" varchar(255),
                                 "data_criacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                 "data_atualizacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                 CONSTRAINT "treino_pkey" PRIMARY KEY ("id_treino"),
                                 CONSTRAINT "treino_id_usuario_fkey" FOREIGN KEY ("id_usuario") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."treino_exercicio" (
                                           "id_treino_exercicio" integer NOT NULL DEFAULT nextval('treino_exercicio_id_treino_exercicio_seq'::regclass),
                                           "id_treino" integer NOT NULL,
                                           "id_exercicio" integer,
                                           "series" integer,
                                           "repeticoes" integer,
                                           "carga" varchar(100),
                                           "tempo_execucao" varchar(100),
                                           "data_criacao" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                           "nome_exercicio" text,
                                           CONSTRAINT "treino_exercicio_pkey" PRIMARY KEY ("id_treino_exercicio"),
                                           CONSTRAINT "treino_exercicio_id_exercicio_fkey" FOREIGN KEY ("id_exercicio") REFERENCES public."exercicio" ("id_exercicio"),
                                           CONSTRAINT "treino_exercicio_id_treino_fkey" FOREIGN KEY ("id_treino") REFERENCES public."treino" ("id_treino")
);

CREATE TABLE public."usuario_medalha" (
                                          "id_usuario_medalha" integer NOT NULL DEFAULT nextval('usuario_medalha_id_usuario_medalha_seq'::regclass),
                                          "id_usuario" integer NOT NULL,
                                          "id_medalha" integer NOT NULL,
                                          "data_conquista" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
                                          CONSTRAINT "usuario_medalha_pkey" PRIMARY KEY ("id_usuario_medalha"),
                                          CONSTRAINT "usuario_medalha_id_usuario_fkey" FOREIGN KEY ("id_usuario") REFERENCES public."usuarios" ("id")
);

CREATE TABLE public."usuarios" (
                                   "id" integer NOT NULL DEFAULT nextval('usuarios_id_seq'::regclass),
                                   "nome" varchar(100) NOT NULL,
                                   "email" varchar(100) NOT NULL,
                                   "senha" varchar(100) NOT NULL,
                                   "nivel" integer DEFAULT 0,
                                   "foto_perfil" text,
                                   "xp" integer DEFAULT 0,
                                   CONSTRAINT "usuarios_pkey" PRIMARY KEY ("id")
);