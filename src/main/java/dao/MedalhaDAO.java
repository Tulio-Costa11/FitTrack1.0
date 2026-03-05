package dao;

import config.ConnectionFactory;
import model.Medalha;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedalhaDAO {

    public Medalha inserir(Medalha m) throws SQLException {
        String sql = "INSERT INTO public.medalhas (nome, descricao, xp_valor, icone) VALUES (?,?,?,?) RETURNING id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            if (m.getDescricao() != null) ps.setString(2, m.getDescricao()); else ps.setNull(2, Types.VARCHAR);
            Integer xpVal = m.getXpValor();
            ps.setInt(3, xpVal == null ? 0 : xpVal);
            ps.setString(4, m.getIcone() != null ? m.getIcone() : "🏆");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) m.setIdMedalha(rs.getInt("id"));
            }
        }
        return m;
    }

    public Medalha buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.medalhas WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Medalha> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.medalhas ORDER BY xp_valor, id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Medalha> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Medalha m) throws SQLException {
        if (m.getIdMedalha() == null) throw new IllegalArgumentException("idMedalha required for atualizar");
        String sql = "UPDATE public.medalhas SET nome=?, descricao=?, xp_valor=?, icone=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            if (m.getDescricao() != null) ps.setString(2, m.getDescricao()); else ps.setNull(2, Types.VARCHAR);
            Integer xpVal = m.getXpValor();
            ps.setInt(3, xpVal == null ? 0 : xpVal);
            ps.setString(4, m.getIcone() != null ? m.getIcone() : "🏆");
            ps.setInt(5, m.getIdMedalha());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.medalhas WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Medalha map(ResultSet rs) throws SQLException {
        Medalha m = new Medalha();
        m.setIdMedalha(rs.getInt("id"));
        m.setNome(rs.getString("nome"));
        m.setDescricao(rs.getString("descricao"));
        m.setXpValor(rs.getInt("xp_valor"));
        m.setIcone(rs.getString("icone"));
        return m;
    }
}
