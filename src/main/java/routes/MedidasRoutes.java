package routes;

import com.google.gson.Gson;
import controller.MedidasController;
import model.Medidas;

public class MedidasRoutes extends BaseRoutes<Medidas> {
    private final MedidasController controller;

    public MedidasRoutes(Gson gson) {
        super(gson);
        this.controller = new MedidasController();
    }

    @Override
    protected String getBasePath() {
        return "medidas";
    }

    @Override
    protected Medidas criar(Medidas obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Medidas buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Medidas> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Medidas obj) throws Exception {
        obj.setIdMedida(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Medidas> getGenericType() {
        return Medidas.class;
    }
}
