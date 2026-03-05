package dao;

import config.ConnectionFactory;
import model.Ranking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RankingDAO {

    public Ranking inserir(Ranking r) throws SQLException {
        String sql = "INSERT INTO public.Ranking (id_usuario, pontuacao, posicao, data_atualizacao) VALUES (?,?,?,?) RETURNING id_ranking, data_atualizacao";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getIdUsuario());
            if (r.getPontuacao() != null) ps.setInt(2, r.getPontuacao()); else ps.setNull(2, Types.INTEGER);
            if (r.getPosicao() != null) ps.setInt(3, r.getPosicao()); else ps.setNull(3, Types.INTEGER);
            if (r.getDataAtualizacao() != null) ps.setTimestamp(4, Timestamp.valueOf(r.getDataAtualizacao())); else ps.setNull(4, Types.TIMESTAMP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r.setIdRanking(rs.getInt("id_ranking"));
                    Timestamp ts = rs.getTimestamp("data_atualizacao");
                    if (ts != null) r.setDataAtualizacao(ts.toLocalDateTime());
                }
            }
        }
        return r;
    }

    public Ranking buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Ranking WHERE id_ranking = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Ranking> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Ranking ORDER BY id_ranking";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Ranking> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Ranking r) throws SQLException {
        if (r.getIdRanking() == null) throw new IllegalArgumentException("idRanking required for atualizar");
        String sql = "UPDATE public.Ranking SET id_usuario=?, pontuacao=?, posicao=?, data_atualizacao=? WHERE id_ranking=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getIdUsuario());
            if (r.getPontuacao() != null) ps.setInt(2, r.getPontuacao()); else ps.setNull(2, Types.INTEGER);
            if (r.getPosicao() != null) ps.setInt(3, r.getPosicao()); else ps.setNull(3, Types.INTEGER);
            if (r.getDataAtualizacao() != null) ps.setTimestamp(4, Timestamp.valueOf(r.getDataAtualizacao())); else ps.setNull(4, Types.TIMESTAMP);
            ps.setInt(5, r.getIdRanking());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Ranking WHERE id_ranking = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Ranking buscarPorUsuarioId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.Ranking WHERE id_usuario = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    private Ranking map(ResultSet rs) throws SQLException {
        Ranking r = new Ranking();
        r.setIdRanking(rs.getInt("id_ranking"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        int i;
        i = rs.getInt("pontuacao"); if (!rs.wasNull()) r.setPontuacao(i);
        i = rs.getInt("posicao"); if (!rs.wasNull()) r.setPosicao(i);
        Timestamp ts = rs.getTimestamp("data_atualizacao");
        if (ts != null) r.setDataAtualizacao(ts.toLocalDateTime());
        return r;
    }
}
