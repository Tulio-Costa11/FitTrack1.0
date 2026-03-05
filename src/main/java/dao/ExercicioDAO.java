package dao;

import config.ConnectionFactory;
import model.Exercicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExercicioDAO {

    public Exercicio inserir(Exercicio e) throws SQLException {
        String sql = "INSERT INTO public.Exercicio (nome, descricao, grupo_muscular, nivel) VALUES (?,?,?,?) RETURNING id_exercicio";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNome());
            if (e.getDescricao() != null) ps.setString(2, e.getDescricao()); else ps.setNull(2, Types.VARCHAR);
            if (e.getGrupoMuscular() != null) ps.setString(3, e.getGrupoMuscular()); else ps.setNull(3, Types.VARCHAR);
            if (e.getNivel() != null) ps.setString(4, e.getNivel()); else ps.setNull(4, Types.VARCHAR);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) e.setIdExercicio(rs.getInt("id_exercicio"));
            }
        }
        return e;
    }

    public Exercicio buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Exercicio WHERE id_exercicio = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Exercicio> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Exercicio ORDER BY id_exercicio";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Exercicio> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Exercicio e) throws SQLException {
        if (e.getIdExercicio() == null) throw new IllegalArgumentException("idExercicio required for atualizar");
        String sql = "UPDATE public.Exercicio SET nome=?, descricao=?, grupo_muscular=?, nivel=? WHERE id_exercicio=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNome());
            if (e.getDescricao() != null) ps.setString(2, e.getDescricao()); else ps.setNull(2, Types.VARCHAR);
            if (e.getGrupoMuscular() != null) ps.setString(3, e.getGrupoMuscular()); else ps.setNull(3, Types.VARCHAR);
            if (e.getNivel() != null) ps.setString(4, e.getNivel()); else ps.setNull(4, Types.VARCHAR);
            ps.setInt(5, e.getIdExercicio());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Exercicio WHERE id_exercicio = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Exercicio map(ResultSet rs) throws SQLException {
        Exercicio e = new Exercicio();
        e.setIdExercicio(rs.getInt("id_exercicio"));
        e.setNome(rs.getString("nome"));
        e.setDescricao(rs.getString("descricao"));
        e.setGrupoMuscular(rs.getString("grupo_muscular"));
        e.setNivel(rs.getString("nivel"));
        return e;
    }
}
