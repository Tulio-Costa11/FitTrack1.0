package controller;

import dao.TreinoDAO;
import model.Treino;

import java.sql.SQLException;
import java.util.List;

public class TreinoController {
    private final TreinoDAO dao = new TreinoDAO();

    public Treino criar(Treino t) throws SQLException { return dao.inserir(t); }
    public Treino buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Treino> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Treino t) throws SQLException { return dao.atualizar(t); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }

    // 📋 Listar treinos do usuário
    public List<Treino> listarPorUsuario(int idUsuario) throws SQLException {
        return dao.listarPorUsuario(idUsuario);
    }
}
