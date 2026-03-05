package controller;

import dao.HistoricoTreinoDAO;
import model.HistoricoTreino;

import java.sql.SQLException;
import java.util.List;

public class HistoricoTreinoController {
    private final HistoricoTreinoDAO dao = new HistoricoTreinoDAO();

    public HistoricoTreino criar(HistoricoTreino h) throws SQLException { return dao.inserir(h); }
    public HistoricoTreino buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<HistoricoTreino> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(HistoricoTreino h) throws SQLException { return dao.atualizar(h); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
    public List<HistoricoTreino> buscarPorUsuarioId(int idUsuario) throws SQLException { return dao.buscarPorUsuarioId(idUsuario); }
}
