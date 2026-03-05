package dao;

import config.ConnectionFactory;
import model.UsuarioMedalha;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioMedalhaDAO {

    public UsuarioMedalha inserir(UsuarioMedalha um) throws SQLException {
        String sql = "INSERT INTO public.Usuario_Medalha (id_usuario, id_medalha, data_conquista) VALUES (?,?,?) RETURNING id_usuario_medalha, data_conquista";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, um.getIdUsuario());
            ps.setInt(2, um.getIdMedalha());
            if (um.getDataConquista() != null) ps.setTimestamp(3, Timestamp.valueOf(um.getDataConquista())); else ps.setNull(3, Types.TIMESTAMP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    um.setIdUsuarioMedalha(rs.getInt("id_usuario_medalha"));
                    Timestamp ts = rs.getTimestamp("data_conquista");
                    if (ts != null) um.setDataConquista(ts.toLocalDateTime());
                }
            }
        }
        return um;
    }

    public UsuarioMedalha buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Usuario_Medalha WHERE id_usuario_medalha = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<UsuarioMedalha> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Usuario_Medalha ORDER BY id_usuario_medalha";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UsuarioMedalha> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(UsuarioMedalha um) throws SQLException {
        if (um.getIdUsuarioMedalha() == null) throw new IllegalArgumentException("idUsuarioMedalha required for atualizar");
        String sql = "UPDATE public.Usuario_Medalha SET id_usuario=?, id_medalha=?, data_conquista=? WHERE id_usuario_medalha=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, um.getIdUsuario());
            ps.setInt(2, um.getIdMedalha());
            if (um.getDataConquista() != null) ps.setTimestamp(3, Timestamp.valueOf(um.getDataConquista())); else ps.setNull(3, Types.TIMESTAMP);
            ps.setInt(4, um.getIdUsuarioMedalha());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Usuario_Medalha WHERE id_usuario_medalha = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<UsuarioMedalha> buscarPorUsuarioId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.Usuario_Medalha WHERE id_usuario = ? ORDER BY data_conquista DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<UsuarioMedalha> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private UsuarioMedalha map(ResultSet rs) throws SQLException {
        UsuarioMedalha um = new UsuarioMedalha();
        um.setIdUsuarioMedalha(rs.getInt("id_usuario_medalha"));
        um.setIdUsuario(rs.getInt("id_usuario"));
        um.setIdMedalha(rs.getInt("id_medalha"));
        Timestamp ts = rs.getTimestamp("data_conquista");
        if (ts != null) um.setDataConquista(ts.toLocalDateTime());
        return um;
    }
}
