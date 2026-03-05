package routes;

import com.google.gson.Gson;
import controller.RankingController;
import model.Ranking;

public class RankingRoutes extends BaseRoutes<Ranking> {
    private final RankingController controller;

    public RankingRoutes(Gson gson) {
        super(gson);
        this.controller = new RankingController();
    }

    @Override
    protected String getBasePath() {
        return "rankings";
    }

    @Override
    protected Ranking criar(Ranking obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Ranking buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Ranking> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Ranking obj) throws Exception {
        obj.setIdRanking(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Ranking> getGenericType() {
        return Ranking.class;
    }
}
