package controller;

import dao.TreinoExercicioDAO;
import model.TreinoExercicio;

import java.sql.SQLException;
import java.util.List;

public class TreinoExercicioController {
    private final TreinoExercicioDAO dao = new TreinoExercicioDAO();

    public TreinoExercicio criar(TreinoExercicio te) throws SQLException { return dao.inserir(te); }
    public TreinoExercicio buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<TreinoExercicio> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(TreinoExercicio te) throws SQLException { return dao.atualizar(te); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
    public List<TreinoExercicio> buscarPorTreinoId(int idTreino) throws SQLException { return dao.buscarPorTreinoId(idTreino); }
}
