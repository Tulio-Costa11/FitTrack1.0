package routes;

import com.google.gson.Gson;
import controller.MedalhaController;
import model.Medalha;

public class MedalhaRoutes extends BaseRoutes<Medalha> {
    private final MedalhaController controller;

    public MedalhaRoutes(Gson gson) {
        super(gson);
        this.controller = new MedalhaController();
    }

    @Override
    protected String getBasePath() {
        return "medalhas";
    }

    @Override
    protected Medalha criar(Medalha obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Medalha buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Medalha> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Medalha obj) throws Exception {
        obj.setIdMedalha(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Medalha> getGenericType() {
        return Medalha.class;
    }
}
