package controller;

import dao.RankingDAO;
import model.Ranking;

import java.sql.SQLException;
import java.util.List;

public class RankingController {
    private final RankingDAO dao = new RankingDAO();

    public Ranking criar(Ranking r) throws SQLException { return dao.inserir(r); }
    public Ranking buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Ranking> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Ranking r) throws SQLException { return dao.atualizar(r); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
    public Ranking buscarPorUsuarioId(int idUsuario) throws SQLException { return dao.buscarPorUsuarioId(idUsuario); }
}
