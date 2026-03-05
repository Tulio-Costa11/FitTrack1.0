package dao;

import config.ConnectionFactory;
import model.Amizade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AmizadeDAO {

    public Amizade inserir(Amizade a) throws SQLException {
    // NOT reordering - preserve sender/receiver relationship
    // idUsuario1 = sender, idUsuario2 = receiver

    String sql = "INSERT INTO public.Amizade (id_usuario1, id_usuario2, status, data_solicitacao) VALUES (?,?,?,?) RETURNING id_amizade, data_solicitacao";

    try (Connection conn = ConnectionFactory.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, a.getIdUsuario1());
        ps.setInt(2, a.getIdUsuario2());

        if (a.getStatus() != null) ps.setString(3, a.getStatus());
        else ps.setNull(3, Types.VARCHAR);

        if (a.getDataSolicitacao() != null)
            ps.setTimestamp(4, Timestamp.valueOf(a.getDataSolicitacao()));
        else
            ps.setNull(4, Types.TIMESTAMP);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                a.setIdAmizade(rs.getInt("id_amizade"));
                Timestamp ts = rs.getTimestamp("data_solicitacao");
                if (ts != null) a.setDataSolicitacao(ts.toLocalDateTime());
            }
        }
    }

    return a;
}


    public Amizade buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Amizade WHERE id_amizade = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Amizade> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Amizade ORDER BY id_amizade";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Amizade> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Amizade a) throws SQLException {
        if (a.getIdAmizade() == null) throw new IllegalArgumentException("idAmizade required for atualizar");
        String sql = "UPDATE public.Amizade SET id_usuario1=?, id_usuario2=?, status=?, data_solicitacao=? WHERE id_amizade=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdUsuario1());
            ps.setInt(2, a.getIdUsuario2());
            if (a.getStatus() != null) ps.setString(3, a.getStatus()); else ps.setNull(3, Types.VARCHAR);
            if (a.getDataSolicitacao() != null) ps.setTimestamp(4, Timestamp.valueOf(a.getDataSolicitacao())); else ps.setNull(4, Types.TIMESTAMP);
            ps.setInt(5, a.getIdAmizade());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Amizade WHERE id_amizade = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // 🔍 Buscar solicitações pendentes para um usuário
    public List<Amizade> buscarSolicitacoesPendentes(int idUsuario) throws SQLException {
        // Retorna TODOS os convites pendentes (enviados E recebidos)
        // idUsuario1 = sender, idUsuario2 = receiver
        // Frontend irá filtrar: recebidos = onde user é id_usuario2, enviados = onde user é id_usuario1
        String sql = "SELECT * FROM public.Amizade WHERE (id_usuario1 = ? OR id_usuario2 = ?) AND status = 'pendente' ORDER BY data_solicitacao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Amizade> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    // 👥 Buscar amigos aceitos de um usuário
    public List<Amizade> buscarAmigosAceitos(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.Amizade WHERE (id_usuario1 = ? OR id_usuario2 = ?) AND status = 'aceito' ORDER BY data_solicitacao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Amizade> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    // ✅ Aceitar solicitação de amizade
    public boolean aceitarSolicitacao(int idAmizade) throws SQLException {
        String sql = "UPDATE public.Amizade SET status = 'aceito' WHERE id_amizade = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAmizade);
            return ps.executeUpdate() > 0;
        }
    }

    // ❌ Rejeitar solicitação de amizade - Delete it completely
    public boolean rejeitarSolicitacao(int idAmizade) throws SQLException {
        String sql = "DELETE FROM public.Amizade WHERE id_amizade = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAmizade);
            return ps.executeUpdate() > 0;
        }
    }

    // 🔍 Verificar se há amizade entre dois usuários (em qualquer direção)
    public Amizade verificarAmizade(int idUsuario1, int idUsuario2) throws SQLException {
        // Verifica ambas as direções: u1->u2 e u2->u1
        String sql = "SELECT * FROM public.Amizade WHERE (id_usuario1 = ? AND id_usuario2 = ?) OR (id_usuario1 = ? AND id_usuario2 = ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario1);
            ps.setInt(2, idUsuario2);
            ps.setInt(3, idUsuario2);
            ps.setInt(4, idUsuario1);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    private Amizade map(ResultSet rs) throws SQLException {
        Amizade a = new Amizade();
        a.setIdAmizade(rs.getInt("id_amizade"));
        a.setIdUsuario1(rs.getInt("id_usuario1"));
        a.setIdUsuario2(rs.getInt("id_usuario2"));
        a.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("data_solicitacao");
        if (ts != null) a.setDataSolicitacao(ts.toLocalDateTime());
        return a;
    }
}
