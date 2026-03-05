package routes;

import com.google.gson.Gson;
import controller.GamificacaoController;
import spark.Request;
import spark.Route;

import java.util.Map;

import static spark.Spark.*;

public class GamificacaoRoutes {
    private final GamificacaoController controller;
    private final Gson gson;

    public GamificacaoRoutes(Gson gson) {
        this.gson = gson;
        this.controller = new GamificacaoController();
    }

    // 🔐 Obtém o ID do usuário da sessão de forma segura
    private Integer getUserIdFromSession(Request req) {
        try {
            Object userId = req.session().attribute("userId");
            if (userId != null) {
                return (Integer) userId;
            }
        } catch (Exception e) {
            // Erro ao obter userId da sessão
        }
        return null;
    }

    public void configurar() {
        path("/gamificacao", () -> {
            // Atualizar gamificação do usuário logado (seguro)
            post("/atualizar", atualizarGamificacao());
            
            // Obter medalhas do usuário logado (seguro)
            get("/medalhas", getMedalhas());
            
            // Obter ranking global
            get("/ranking", getRanking());
            get("/ranking/:limite", getRanking());
        });
    }

    private Route atualizarGamificacao() {
        return (req, res) -> {
            res.type("application/json");
            try {
                Integer idUsuario = getUserIdFromSession(req);
                if (idUsuario == null) {
                    res.status(401);
                    return gson.toJson(Map.of(
                        "success", false,
                        "error", "Não autenticado"
                    ));
                }
                controller.atualizarGamificacao(idUsuario);
                return gson.toJson(Map.of(
                    "success", true,
                    "message", "Gamificação atualizada com sucesso!"
                ));
            } catch (java.sql.SQLException e) {
                res.status(500);
                return gson.toJson(Map.of(
                    "success", false,
                    "error", e.getMessage()
                ));
            }
        };
    }

    private Route getMedalhas() {
        return (req, res) -> {
            res.type("application/json");
            try {
                Integer idUsuario = getUserIdFromSession(req);
                if (idUsuario == null) {
                    res.status(401);
                    return gson.toJson(Map.of("error", "Não autenticado"));
                }
                return gson.toJson(controller.getMedalhasUsuario(idUsuario));
            } catch (java.sql.SQLException e) {
                res.status(500);
                return gson.toJson(Map.of("error", e.getMessage()));
            }
        };
    }

    private Route getRanking() {
        return (req, res) -> {
            res.type("application/json");
            try {
                String limiteParam = req.params(":limite");
                int limite = limiteParam != null ? Integer.parseInt(limiteParam) : 10;
                return gson.toJson(controller.getRankingGlobal(limite));
            } catch (NumberFormatException e) {
                res.status(400);
                return gson.toJson(Map.of("error", "Limite inválido"));
            } catch (java.sql.SQLException e) {
                res.status(500);
                return gson.toJson(Map.of("error", e.getMessage()));
            }
        };
    }
}
