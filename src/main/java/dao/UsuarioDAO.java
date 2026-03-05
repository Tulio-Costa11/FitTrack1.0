package dao;

import config.ConnectionFactory;
import model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO public.usuarios (nome, email, senha, nivel, foto_perfil) " +
                "VALUES (?,?,?,?,?) RETURNING id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash()); // já deve vir com hash
            ps.setInt(4, 0); 
            ps.setString(5, u.getFotoPerfil());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u.setIdUsuario(rs.getInt("id"));
                }
            }
            return u;
        }
    }

    /** Agora login não verifica mais senha — retorna o usuário pelo email */
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM public.usuarios WHERE email = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.usuarios WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.usuarios ORDER BY id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Usuario> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Usuario u) throws SQLException {
        if (u.getIdUsuario() == null) throw new IllegalArgumentException("idUsuario required for atualizar");

        if (u.getSenhaHash() == null || u.getSenhaHash().trim().isEmpty()) {
            String sql = "UPDATE public.usuarios SET nome=?, email=?, nivel=?, foto_perfil=? WHERE id=?";
            try (Connection conn = ConnectionFactory.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getNome());
                ps.setString(2, u.getEmail());
                Integer nivel = u.getNivel();
                ps.setInt(3, nivel == null ? 0 : nivel);
                ps.setString(4, u.getFotoPerfil());
                ps.setInt(5, u.getIdUsuario());
                return ps.executeUpdate() > 0;
            }
        } else {
            String sql = "UPDATE public.usuarios SET nome=?, email=?, senha=?, nivel=?, foto_perfil=? WHERE id=?";
            try (Connection conn = ConnectionFactory.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getNome());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getSenhaHash()); // hash novo
                Integer nivel = u.getNivel();
                ps.setInt(4, nivel == null ? 0 : nivel);
                ps.setString(5, u.getFotoPerfil());
                ps.setInt(6, u.getIdUsuario());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public List<Usuario> buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT * FROM public.usuarios WHERE LOWER(nome) LIKE LOWER(?) ORDER BY nome LIMIT 20";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nome + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Usuario> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.usuarios WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update user's XP and level (for gamification)
     */
    public boolean atualizarXpENivel(int idUsuario, int xp, int nivel) throws SQLException {
        String sql = "UPDATE public.usuarios SET xp=?, nivel=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, xp);
            ps.setInt(2, nivel);
            ps.setInt(3, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha"));
        u.setNivel(rs.getInt("nivel"));
        u.setFotoPerfil(rs.getString("foto_perfil"));
        
        // Add XP if column exists
        try {
            u.setXp(rs.getInt("xp"));
        } catch (SQLException e) {
            u.setXp(0); // Default if column doesn't exist yet
        }
        
        return u;
    }
}
