package routes;

import com.google.gson.Gson;
import controller.TreinoController;
import model.Treino;
import static spark.Spark.*;

public class TreinoRoutes extends BaseRoutes<Treino> {
    private final TreinoController controller;

    public TreinoRoutes(Gson gson) {
        super(gson);
        this.controller = new TreinoController();
    }

    @Override
    protected String getBasePath() {
        return "treinos";
    }

    @Override
    protected Treino criar(Treino obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Treino buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Treino> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Treino obj) throws Exception {
        obj.setIdTreino(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Treino> getGenericType() {
        return Treino.class;
    }

    // 📋 Adiciona endpoint para listar treinos do usuário
    @Override
    public void configurar() {
        path("/" + getBasePath(), () -> {
            // Listar treinos do usuário logado (seguro)
            get("/usuario", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.listarPorUsuario(idUsuario));
                } catch (java.sql.SQLException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao listar treinos: " + e.getMessage());
                }
            });
        });

        // Registra as rotas CRUD básicas
        super.configurar();
    }
}
