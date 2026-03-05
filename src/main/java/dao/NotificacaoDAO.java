package dao;

import config.ConnectionFactory;
import model.Notificacao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificacaoDAO {

    public Notificacao inserir(Notificacao n) throws SQLException {
        String sql = "INSERT INTO public.notificacoes (id_usuario, id_remetente, tipo, mensagem, lida, data_criacao) " +
                "VALUES (?,?,?,?,?,?) RETURNING id_notificacao";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n.getIdUsuario());
            if (n.getIdRemetente() != null) ps.setInt(2, n.getIdRemetente()); else ps.setNull(2, Types.INTEGER);
            if (n.getTipo() != null) ps.setString(3, n.getTipo()); else ps.setNull(3, Types.VARCHAR);
            if (n.getMensagem() != null) ps.setString(4, n.getMensagem()); else ps.setNull(4, Types.VARCHAR);
            ps.setBoolean(5, Boolean.TRUE.equals(n.getLida()));
            if (n.getDataCriacao() != null) ps.setTimestamp(6, Timestamp.valueOf(n.getDataCriacao())); 
            else ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) n.setIdNotificacao(rs.getInt("id_notificacao"));
            }
        }
        return n;
    }

    public Notificacao buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.notificacoes WHERE id_notificacao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Notificacao> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.notificacoes ORDER BY data_criacao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Notificacao> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Notificacao n) throws SQLException {
        if (n.getIdNotificacao() == null) throw new IllegalArgumentException("idNotificacao required for atualizar");
        String sql = "UPDATE public.notificacoes SET id_usuario=?, id_remetente=?, tipo=?, mensagem=?, lida=?, data_criacao=? WHERE id_notificacao=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n.getIdUsuario());
            if (n.getIdRemetente() != null) ps.setInt(2, n.getIdRemetente()); else ps.setNull(2, Types.INTEGER);
            if (n.getTipo() != null) ps.setString(3, n.getTipo()); else ps.setNull(3, Types.VARCHAR);
            if (n.getMensagem() != null) ps.setString(4, n.getMensagem()); else ps.setNull(4, Types.VARCHAR);
            ps.setBoolean(5, Boolean.TRUE.equals(n.getLida()));
            if (n.getDataCriacao() != null) ps.setTimestamp(6, Timestamp.valueOf(n.getDataCriacao())); 
            else ps.setNull(6, Types.TIMESTAMP);
            ps.setInt(7, n.getIdNotificacao());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.notificacoes WHERE id_notificacao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Notificacao> buscarPorUsuarioId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.notificacoes WHERE id_usuario = ? ORDER BY data_criacao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Notificacao> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public int contarNaoLidas(int idUsuario) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM public.notificacoes WHERE id_usuario = ? AND lida = false";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
                return 0;
            }
        }
    }

    public boolean marcarComoLida(int idNotificacao) throws SQLException {
        String sql = "UPDATE public.notificacoes SET lida = true WHERE id_notificacao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idNotificacao);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean marcarTodasComoLidas(int idUsuario) throws SQLException {
        String sql = "UPDATE public.notificacoes SET lida = true WHERE id_usuario = ? AND lida = false";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Notificacao map(ResultSet rs) throws SQLException {
        Notificacao n = new Notificacao();
        n.setIdNotificacao(rs.getInt("id_notificacao"));
        n.setIdUsuario(rs.getInt("id_usuario"));
        int idRem = rs.getInt("id_remetente"); 
        if (!rs.wasNull()) n.setIdRemetente(idRem);
        n.setTipo(rs.getString("tipo"));
        n.setMensagem(rs.getString("mensagem"));
        n.setLida(rs.getBoolean("lida"));
        Timestamp ts = rs.getTimestamp("data_criacao");
        if (ts != null) n.setDataCriacao(ts.toLocalDateTime());
        return n;
    }
}
