package app;

import config.GsonFactory;
import routes.*;
import spark.Spark;

import static spark.Spark.*;

public class App {
    public static void main(String[] args) {

        // Porta do servidor
        port(3002);

        // Arquivos estáticos — HTML, CSS, JS, imagens
        staticFiles.location("/public");

        // ============================================
        // 🌐 CORS — permite acesso de qualquer origem
        // ============================================
        before((request, response) -> {
            // 🔐 Configuração de CORS com suporte a cookies/sessões
            String origin = request.headers("Origin");
            if (origin != null) {
                response.header("Access-Control-Allow-Origin", origin);
            } else {
                response.header("Access-Control-Allow-Origin", request.host());
            }
            response.header("Access-Control-Allow-Credentials", "true");
            response.header("Access-Control-Allow-Headers", "Content-Type,Authorization");
            response.header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
            response.header("Access-Control-Max-Age", "3600");
        });

        // Tratar requisições OPTIONS (preflight do CORS)
        options("/*", (request, response) -> {
            String origin = request.headers("Origin");
            if (origin != null) {
                response.header("Access-Control-Allow-Origin", origin);
            } else {
                response.header("Access-Control-Allow-Origin", request.host());
            }
            response.header("Access-Control-Allow-Credentials", "true");
            response.header("Access-Control-Allow-Headers", "Content-Type,Authorization");
            response.header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
            return "OK";
        });

        // Gson configurado
        var gson = GsonFactory.createGson();

        // ============================================
        // 📌 Registro das rotas normais do sistema
        // ============================================
        new UsuarioRoutes(gson).configurar();
        new TreinoRoutes(gson).configurar();
        new ExercicioRoutes(gson).configurar();
        new HistoricoTreinoRoutes(gson).configurar();
        new MedidasRoutes(gson).configurar();
        new AmizadeRoutes(gson).configurar();
        new MedalhaRoutes(gson).configurar();
        new UsuarioMedalhaRoutes(gson).configurar();
        new TreinoExercicioRoutes(gson).configurar();
        new RankingRoutes(gson).configurar();
        new GamificacaoRoutes(gson).configurar();
        new NotificacaoRoutes(gson).configurar();

        // ============================================
        // 🤖 IA — Rotas da Inteligência Artificial
        // ============================================
        String azureOpenAIKey = System.getenv("AZURE_OPENAI_KEY");
        if (azureOpenAIKey != null && !azureOpenAIKey.isBlank()) {
            new IARoutes(gson).configurar();
        } else {
            System.out.println("[App] Rotas de IA desabilitadas (AZURE_OPENAI_KEY não configurada).");
        }

        // ============================================
        // Página inicial
        // ============================================
        get("/", (req, res) -> {
            res.redirect("/html/auth.html");
            return null;
        });

        // Inicializa Spark
        awaitInitialization();

        System.out.println("===============================================");
        System.out.println("   ✅ FitTrack Server Rodando!");
        System.out.println("   🌍 http://localhost:3002");
        System.out.println("   🔐 Acesse: http://localhost:3002/html/auth.html");
        System.out.println("===============================================");

        // Exibir DDL aproximado do schema atual (equivalente ao "SHOW CREATE")
        // Isso ajuda a verificar rapidamente como as tabelas estão no banco em runtime.
        // Caso não deseje imprimir sempre, proteger com uma variável de ambiente.
        try {
            String enabled = System.getenv("SHOW_CREATE_ON_START");
            if (enabled == null || enabled.equalsIgnoreCase("true") || enabled.equals("1")) {
                ShowCreate.printCurrentSchema();
            }
        } catch (Exception e) {
            System.out.println("[App] Falha ao imprimir DDL do schema: " + e.getMessage());
        }

        // Shutdown limpo
        Runtime.getRuntime().addShutdownHook(new Thread(Spark::stop));
    }
}
