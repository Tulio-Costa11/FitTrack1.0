package controller;

import dao.UsuarioMedalhaDAO;
import model.UsuarioMedalha;

import java.sql.SQLException;
import java.util.List;

public class UsuarioMedalhaController {
    private final UsuarioMedalhaDAO dao = new UsuarioMedalhaDAO();

    public UsuarioMedalha criar(UsuarioMedalha um) throws SQLException { return dao.inserir(um); }
    public UsuarioMedalha buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<UsuarioMedalha> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(UsuarioMedalha um) throws SQLException { return dao.atualizar(um); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
}
