package routes;

import com.google.gson.Gson;
import spark.Request;
import spark.Route;
import static spark.Spark.*;

public abstract class BaseRoutes<T> {
    protected final Gson gson;

    public BaseRoutes(Gson gson) {
        this.gson = gson;
    }

    // 🔐 Obtém o ID do usuário da sessão de forma segura
    protected Integer getUserIdFromSession(Request req) {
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

    // 🔐 Valida se o usuário está autenticado
    protected boolean isAuthenticated(Request req) {
        return getUserIdFromSession(req) != null;
    }

    // Nome base da rota (ex: "usuarios", "treinos", etc.)
    protected abstract String getBasePath();

    // Métodos CRUD abstratos implementados pelas subclasses
    protected abstract T criar(T obj) throws Exception;
    protected abstract T buscarPorId(int id) throws Exception;
    protected abstract java.util.List<T> listarTodos() throws Exception;
    protected abstract boolean atualizar(int id, T obj) throws Exception;
    protected abstract boolean excluir(int id) throws Exception;
    protected abstract Class<T> getGenericType();

    public void configurar() {
        path("/" + getBasePath(), () -> {
            get("", json(listarTodosRoute()));
            get("/:id", json(buscarRoute()));
            post("", json(criarRoute()));
            put("/:id", json(atualizarRoute()));
            delete("/:id", json(excluirRoute()));
        });
    }

    // --- Assistentes JSON ---
    private Route json(Route route) {
        return (req, res) -> {
            res.type("application/json");
            return route.handle(req, res);
        };
    }

    // --- Implementações das rotas reais ---
    private Route listarTodosRoute() {
        return (req, res) -> gson.toJson(listarTodos());
    }

    private Route buscarRoute() {
        return (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            T obj = buscarPorId(id);
            if (obj == null) {
                res.status(404);
                return gson.toJson("Registro não encontrado");
            }
            return gson.toJson(obj);
        };
    }

    private Route criarRoute() {
        return (req, res) -> {
            try {
                T obj = gson.fromJson(req.body(), getGenericType());
                return gson.toJson(criar(obj));
            } catch (Exception e) {
                res.status(500);
                // Erro ao criar recurso
                return gson.toJson("Erro ao criar: " + e.getMessage());
            }
        };
    }

    private Route atualizarRoute() {
        return (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                T obj = gson.fromJson(req.body(), getGenericType());
                atualizar(id, obj);
                return gson.toJson("Atualizado com sucesso");
            } catch (Exception e) {
                res.status(500);
                return gson.toJson("Erro ao atualizar: " + e.getMessage());
            }
        };
    }

    private Route excluirRoute() {
        return (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            excluir(id);
            return gson.toJson("Excluído com sucesso");
        };
    }
}
