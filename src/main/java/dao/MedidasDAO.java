package dao;

import config.ConnectionFactory;
import model.Medidas;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedidasDAO {

    public Medidas inserir(Medidas m) throws SQLException {
        String sql = "INSERT INTO public.Medidas (id_usuario, peso, imc, cintura, peito, biceps) VALUES (?,?,?,?,?,?) RETURNING id_medida, data_registro";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdUsuario());
            if (m.getPeso() != null) ps.setBigDecimal(2, java.math.BigDecimal.valueOf(m.getPeso())); else ps.setNull(2, Types.DECIMAL);
            if (m.getImc() != null) ps.setBigDecimal(3, java.math.BigDecimal.valueOf(m.getImc())); else ps.setNull(3, Types.DECIMAL);
            if (m.getCintura() != null) ps.setBigDecimal(4, java.math.BigDecimal.valueOf(m.getCintura())); else ps.setNull(4, Types.DECIMAL);
            if (m.getPeito() != null) ps.setBigDecimal(5, java.math.BigDecimal.valueOf(m.getPeito())); else ps.setNull(5, Types.DECIMAL);
            if (m.getBiceps() != null) ps.setBigDecimal(6, java.math.BigDecimal.valueOf(m.getBiceps())); else ps.setNull(6, Types.DECIMAL);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    m.setIdMedida(rs.getInt("id_medida"));
                    Timestamp ts = rs.getTimestamp("data_registro");
                    if (ts != null) m.setDataRegistro(ts.toLocalDateTime());
                }
            }
        }
        return m;
    }

    public Medidas buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Medidas WHERE id_medida = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<Medidas> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Medidas ORDER BY id_medida";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Medidas> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(Medidas m) throws SQLException {
        if (m.getIdMedida() == null) throw new IllegalArgumentException("idMedida required for atualizar");
        String sql = "UPDATE public.Medidas SET id_usuario=?, peso=?, imc=?, cintura=?, peito=?, biceps=? WHERE id_medida=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdUsuario());
            if (m.getPeso() != null) ps.setBigDecimal(2, java.math.BigDecimal.valueOf(m.getPeso())); else ps.setNull(2, Types.DECIMAL);
            if (m.getImc() != null) ps.setBigDecimal(3, java.math.BigDecimal.valueOf(m.getImc())); else ps.setNull(3, Types.DECIMAL);
            if (m.getCintura() != null) ps.setBigDecimal(4, java.math.BigDecimal.valueOf(m.getCintura())); else ps.setNull(4, Types.DECIMAL);
            if (m.getPeito() != null) ps.setBigDecimal(5, java.math.BigDecimal.valueOf(m.getPeito())); else ps.setNull(5, Types.DECIMAL);
            if (m.getBiceps() != null) ps.setBigDecimal(6, java.math.BigDecimal.valueOf(m.getBiceps())); else ps.setNull(6, Types.DECIMAL);
            ps.setInt(7, m.getIdMedida());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Medidas WHERE id_medida = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Medidas map(ResultSet rs) throws SQLException {
        Medidas m = new Medidas();
        m.setIdMedida(rs.getInt("id_medida"));
        m.setIdUsuario(rs.getInt("id_usuario"));
        java.math.BigDecimal bd;
        bd = rs.getBigDecimal("peso"); if (bd != null) m.setPeso(bd.doubleValue());
        bd = rs.getBigDecimal("imc"); if (bd != null) m.setImc(bd.doubleValue());
        bd = rs.getBigDecimal("cintura"); if (bd != null) m.setCintura(bd.doubleValue());
        bd = rs.getBigDecimal("peito"); if (bd != null) m.setPeito(bd.doubleValue());
        bd = rs.getBigDecimal("biceps"); if (bd != null) m.setBiceps(bd.doubleValue());
        Timestamp ts = rs.getTimestamp("data_registro");
        if (ts != null) m.setDataRegistro(ts.toLocalDateTime());
        return m;
    }
}
