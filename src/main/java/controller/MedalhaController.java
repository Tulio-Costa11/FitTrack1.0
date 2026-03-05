package controller;

import dao.MedalhaDAO;
import model.Medalha;

import java.sql.SQLException;
import java.util.List;

public class MedalhaController {
    private final MedalhaDAO dao = new MedalhaDAO();

    public Medalha criar(Medalha m) throws SQLException { return dao.inserir(m); }
    public Medalha buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Medalha> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Medalha m) throws SQLException { return dao.atualizar(m); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
}
