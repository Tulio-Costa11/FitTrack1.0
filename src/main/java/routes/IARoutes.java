package routes;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import model.Treino;
import service.AzureAIService;

import java.sql.SQLException;

import static spark.Spark.*;

public class IARoutes {

    private final Gson gson;
    private final AzureAIService iaService;

    public IARoutes(Gson gson) {
        this.gson = gson;
        this.iaService = new AzureAIService();
    }

    public void configurar() {

        // ============================
        // 🔵 ROTA ANTIGA — PERGUNTA NORMAL
        // ============================
        post("/ia/perguntar", (req, res) -> {
            res.type("application/json");

            JsonObject body = gson.fromJson(req.body(), JsonObject.class);

            if (body == null || !body.has("pergunta")) {
                res.status(400);
                return "{\"erro\":\"Faltou a pergunta.\"}";
            }

            String pergunta = body.get("pergunta").getAsString();

            String resposta = iaService.gerarResposta(pergunta);

            JsonObject json = new JsonObject();
            json.addProperty("resposta", resposta);

            return json.toString();
        });


        // ============================
        // 🔴 NOVA ROTA — GERAR TREINO AUTOMATICAMENTE E SALVAR NO BANCO
        // ============================
        post("/ia/gerar-treino", (req, res) -> {
            res.type("application/json");

            JsonObject body = gson.fromJson(req.body(), JsonObject.class);

            // 🔒 validar entrada
            if (body == null ||
                !body.has("idUsuario") ||
                !body.has("pedido")) {

                res.status(400);
                return "{\"erro\":\"Campos obrigatórios: idUsuario, pedido.\"}";
            }

            int idUsuario = body.get("idUsuario").getAsInt();
            String pedido = body.get("pedido").getAsString();

            try {
                // 🔥 chama IA + salva treino + salva exercícios
                Treino treinoCriado = iaService.gerarTreinoAutomatico(idUsuario, pedido);

                // 📦 resposta JSON para o front
                JsonObject json = new JsonObject();
                json.addProperty("status", "ok");
                json.addProperty("idTreino", treinoCriado.getIdTreino());
                json.addProperty("nome", treinoCriado.getNome());
                json.addProperty("objetivo", treinoCriado.getObjetivo());

                return json.toString();

            } catch (SQLException | RuntimeException e) {
                // Erro ao gerar treino

                JsonObject erro = new JsonObject();
                erro.addProperty("status", "erro");
                erro.addProperty("mensagem", "Falha ao gerar treino: " + e.getMessage());

                res.status(500);
                return gson.toJson(erro);
            }
        });
    }
}
