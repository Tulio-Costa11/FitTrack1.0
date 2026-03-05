package controller;

import dao.ExercicioDAO;
import model.Exercicio;

import java.sql.SQLException;
import java.util.List;

public class ExercicioController {
    private final ExercicioDAO dao = new ExercicioDAO();

    public Exercicio criar(Exercicio e) throws SQLException { return dao.inserir(e); }
    public Exercicio buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Exercicio> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Exercicio e) throws SQLException { return dao.atualizar(e); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
}
