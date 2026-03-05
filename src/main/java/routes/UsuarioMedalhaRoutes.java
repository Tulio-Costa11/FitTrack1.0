package routes;

import com.google.gson.Gson;
import controller.UsuarioMedalhaController;
import model.UsuarioMedalha;

public class UsuarioMedalhaRoutes extends BaseRoutes<UsuarioMedalha> {
    private final UsuarioMedalhaController controller;

    public UsuarioMedalhaRoutes(Gson gson) {
        super(gson);
        this.controller = new UsuarioMedalhaController();
    }

    @Override
    protected String getBasePath() {
        return "usuario-medalhas";
    }

    @Override
    protected UsuarioMedalha criar(UsuarioMedalha obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected UsuarioMedalha buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<UsuarioMedalha> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, UsuarioMedalha obj) throws Exception {
        obj.setIdUsuarioMedalha(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<UsuarioMedalha> getGenericType() {
        return UsuarioMedalha.class;
    }
}
