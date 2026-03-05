package controller;

import dao.AmizadeDAO;
import model.Amizade;

import java.sql.SQLException;
import java.util.List;

public class AmizadeController {
    private final AmizadeDAO dao = new AmizadeDAO();

    public Amizade criar(Amizade a) throws SQLException { return dao.inserir(a); }
    public Amizade buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Amizade> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Amizade a) throws SQLException { return dao.atualizar(a); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }

    // 🎯 Novos métodos para sistema de convites
    public List<Amizade> buscarSolicitacoesPendentes(int idUsuario) throws SQLException {
        return dao.buscarSolicitacoesPendentes(idUsuario);
    }

    public List<Amizade> buscarAmigosAceitos(int idUsuario) throws SQLException {
        return dao.buscarAmigosAceitos(idUsuario);
    }

    public boolean aceitarSolicitacao(int idAmizade) throws SQLException {
        return dao.aceitarSolicitacao(idAmizade);
    }

    public boolean rejeitarSolicitacao(int idAmizade) throws SQLException {
        return dao.rejeitarSolicitacao(idAmizade);
    }

    public Amizade verificarAmizade(int idUsuario1, int idUsuario2) throws SQLException {
        return dao.verificarAmizade(idUsuario1, idUsuario2);
    }
}
