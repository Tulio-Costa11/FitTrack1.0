package controller;

import dao.MedidasDAO;
import model.Medidas;

import java.sql.SQLException;
import java.util.List;

public class MedidasController {
    private final MedidasDAO dao = new MedidasDAO();

    public Medidas criar(Medidas m) throws SQLException { return dao.inserir(m); }
    public Medidas buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Medidas> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Medidas m) throws SQLException { return dao.atualizar(m); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
}
