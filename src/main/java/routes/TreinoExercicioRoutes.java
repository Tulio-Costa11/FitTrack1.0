package routes;

import com.google.gson.Gson;
import controller.TreinoExercicioController;
import model.TreinoExercicio;
import static spark.Spark.*;

public class TreinoExercicioRoutes extends BaseRoutes<TreinoExercicio> {
    private final TreinoExercicioController controller;

    public TreinoExercicioRoutes(Gson gson) {
        super(gson);
        this.controller = new TreinoExercicioController();
    }

    @Override
    protected String getBasePath() {
        return "treino-exercicio";
    }

    @Override
    protected TreinoExercicio criar(TreinoExercicio obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected TreinoExercicio buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<TreinoExercicio> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, TreinoExercicio obj) throws Exception {
        obj.setIdTreinoExercicio(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<TreinoExercicio> getGenericType() {
        return TreinoExercicio.class;
    }

    @Override
    public void configurar() {
        // Registra rotas específicas ANTES de super.configurar()
        path("/" + getBasePath(), () -> {
            // Buscar exercícios de um treino específico
            get("/treino/:idTreino", (req, res) -> {
                res.type("application/json");
                try {
                    int idTreino = Integer.parseInt(req.params(":idTreino"));
                    return gson.toJson(controller.buscarPorTreinoId(idTreino));
                } catch (NumberFormatException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar exercícios do treino: " + e.getMessage());
                }
            });
        });

        // Registra as rotas CRUD básicas APÓS as rotas específicas
        super.configurar();
    }
}
