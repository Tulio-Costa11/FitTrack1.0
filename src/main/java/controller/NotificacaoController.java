package controller;

import dao.NotificacaoDAO;
import model.Notificacao;

import java.sql.SQLException;
import java.util.List;

public class NotificacaoController {
    private final NotificacaoDAO dao = new NotificacaoDAO();

    public Notificacao criar(Notificacao n) throws SQLException { return dao.inserir(n); }
    public Notificacao buscarPorId(int id) throws SQLException { return dao.buscarPorId(id); }
    public List<Notificacao> listarTodos() throws SQLException { return dao.listarTodos(); }
    public boolean atualizar(Notificacao n) throws SQLException { return dao.atualizar(n); }
    public boolean excluir(int id) throws SQLException { return dao.excluirPorId(id); }
    public List<Notificacao> buscarPorUsuarioId(int idUsuario) throws SQLException { return dao.buscarPorUsuarioId(idUsuario); }
    public int contarNaoLidas(int idUsuario) throws SQLException { return dao.contarNaoLidas(idUsuario); }
    public boolean marcarComoLida(int idNotificacao) throws SQLException { return dao.marcarComoLida(idNotificacao); }
    public boolean marcarTodasComoLidas(int idUsuario) throws SQLException { return dao.marcarTodasComoLidas(idUsuario); }
}
