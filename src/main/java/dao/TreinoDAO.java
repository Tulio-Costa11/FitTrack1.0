package dao;

import config.ConnectionFactory;
import model.Treino;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreinoDAO {

    public Treino inserir(Treino t) throws SQLException {
        String sql = "INSERT INTO public.Treino (id_usuario, nome, objetivo) VALUES (?,?,?) RETURNING id_treino, data_criacao";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getIdUsuario());
            ps.setString(2, t.getNome());
            if (t.getObjetivo() != null) ps.setString(3, t.getObjetivo()); else ps.setNull(3, Types.VARCHAR);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t.setIdTreino(rs.getInt("id_treino"));
                    Timestamp ts = rs.getTimestamp("data_criacao");
                    if (ts != null) t.setDataCriacao(ts.toLocalDateTime());
                }
            }
        }
        return t;
    }

    public Treino buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Treino WHERE id_treino = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Treino> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Treino ORDER BY id_treino";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Treino> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    // 📋 Listar treinos por usuário
    public List<Treino> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.Treino WHERE id_usuario = ? ORDER BY data_criacao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Treino> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public boolean atualizar(Treino t) throws SQLException {
        if (t.getIdTreino() == null) throw new IllegalArgumentException("idTreino required for atualizar");
        String sql = "UPDATE public.Treino SET id_usuario=?, nome=?, objetivo=? WHERE id_treino=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getIdUsuario());
            ps.setString(2, t.getNome());
            if (t.getObjetivo() != null) ps.setString(3, t.getObjetivo()); else ps.setNull(3, Types.VARCHAR);
            ps.setInt(4, t.getIdTreino());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Treino WHERE id_treino = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Treino map(ResultSet rs) throws SQLException {
        Treino t = new Treino();
        t.setIdTreino(rs.getInt("id_treino"));
        t.setIdUsuario(rs.getInt("id_usuario"));
        t.setNome(rs.getString("nome"));
        t.setObjetivo(rs.getString("objetivo"));
        Timestamp ts = rs.getTimestamp("data_criacao");
        if (ts != null) t.setDataCriacao(ts.toLocalDateTime());
        return t;
    }
}
