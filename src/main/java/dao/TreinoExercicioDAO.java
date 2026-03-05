package dao;

import config.ConnectionFactory;
import model.TreinoExercicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreinoExercicioDAO {

    public TreinoExercicio inserir(TreinoExercicio te) throws SQLException {
        String sql = "INSERT INTO public.Treino_Exercicio " +
                "(id_treino, id_exercicio, nome_exercicio, series, repeticoes, carga, tempo_execucao) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_treino_exercicio";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, te.getIdTreino());
            
            if (te.getIdExercicio() != null) {
                ps.setInt(2, te.getIdExercicio());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            
            if (te.getNomeExercicio() != null) {
                ps.setString(3, te.getNomeExercicio());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            
            if (te.getSeries() != null) {
                ps.setInt(4, te.getSeries());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            
            if (te.getRepeticoes() != null) {
                ps.setInt(5, te.getRepeticoes());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            if (te.getCarga() != null) {
                ps.setString(6, String.valueOf(te.getCarga()));
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            
            if (te.getTempoExecucao() != null) {
                ps.setString(7, te.getTempoExecucao());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    te.setIdTreinoExercicio(rs.getInt("id_treino_exercicio"));
                }
            }
        }
        return te;
    }

    public TreinoExercicio buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Treino_Exercicio WHERE id_treino_exercicio = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<TreinoExercicio> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Treino_Exercicio ORDER BY id_treino_exercicio";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TreinoExercicio> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(TreinoExercicio te) throws SQLException {
        if (te.getIdTreinoExercicio() == null) throw new IllegalArgumentException("idTreinoExercicio required for atualizar");
        String sql = "UPDATE public.Treino_Exercicio SET id_treino=?, id_exercicio=?, nome_exercicio=?, series=?, repeticoes=?, carga=?, tempo_execucao=? WHERE id_treino_exercicio=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, te.getIdTreino());
            if (te.getIdExercicio() != null) ps.setInt(2, te.getIdExercicio()); else ps.setNull(2, Types.INTEGER);
            if (te.getNomeExercicio() != null) ps.setString(3, te.getNomeExercicio()); else ps.setNull(3, Types.VARCHAR);
            if (te.getSeries() != null) ps.setInt(4, te.getSeries()); else ps.setNull(4, Types.INTEGER);
            if (te.getRepeticoes() != null) ps.setInt(5, te.getRepeticoes()); else ps.setNull(5, Types.INTEGER);
            if (te.getCarga() != null) ps.setString(6, String.valueOf(te.getCarga())); else ps.setNull(6, Types.VARCHAR);
            if (te.getTempoExecucao() != null) ps.setString(7, te.getTempoExecucao()); else ps.setNull(7, Types.VARCHAR);
            ps.setInt(8, te.getIdTreinoExercicio());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Treino_Exercicio WHERE id_treino_exercicio = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<TreinoExercicio> buscarPorTreinoId(int idTreino) throws SQLException {
        String sql = "SELECT * FROM public.Treino_Exercicio WHERE id_treino = ? ORDER BY id_treino_exercicio";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTreino);
            try (ResultSet rs = ps.executeQuery()) {
                List<TreinoExercicio> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private TreinoExercicio map(ResultSet rs) throws SQLException {
        TreinoExercicio te = new TreinoExercicio();
        te.setIdTreinoExercicio(rs.getInt("id_treino_exercicio"));
        te.setIdTreino(rs.getInt("id_treino"));
        
        Integer idEx = rs.getInt("id_exercicio");
        if (!rs.wasNull()) te.setIdExercicio(idEx);
        
        String nomeEx = rs.getString("nome_exercicio");
        if (nomeEx != null) te.setNomeExercicio(nomeEx);
        
        int series = rs.getInt("series");
        if (!rs.wasNull()) te.setSeries(series);
        
        int repeticoes = rs.getInt("repeticoes");
        if (!rs.wasNull()) te.setRepeticoes(repeticoes);
        
        String cargaStr = rs.getString("carga");
        if (cargaStr != null) {
            try {
                te.setCarga(Double.valueOf(cargaStr));
            } catch (NumberFormatException e) {
                // If carga is not a valid number, skip
            }
        }
        
        String tempo = rs.getString("tempo_execucao");
        te.setTempoExecucao(tempo);
        
        return te;
    }
}
