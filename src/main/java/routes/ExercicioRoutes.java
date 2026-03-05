package routes;

import com.google.gson.Gson;
import controller.ExercicioController;
import model.Exercicio;

public class ExercicioRoutes extends BaseRoutes<Exercicio> {
    private final ExercicioController controller;

    public ExercicioRoutes(Gson gson) {
        super(gson);
        this.controller = new ExercicioController();
    }

    @Override
    protected String getBasePath() {
        return "exercicios";
    }

    @Override
    protected Exercicio criar(Exercicio obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Exercicio buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Exercicio> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Exercicio obj) throws Exception {
        obj.setIdExercicio(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Exercicio> getGenericType() {
        return Exercicio.class;
    }
}
