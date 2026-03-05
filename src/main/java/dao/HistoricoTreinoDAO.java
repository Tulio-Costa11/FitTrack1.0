package dao;

import config.ConnectionFactory;
import model.HistoricoTreino;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistoricoTreinoDAO {

    public HistoricoTreino inserir(HistoricoTreino h) throws SQLException {
        String sql = "INSERT INTO public.Historico_Treino (id_usuario, id_treino, data_execucao, duracao, observacoes) " +
                "VALUES (?,?,?,?,?) RETURNING id_historico";
        
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, h.getIdUsuario());
            ps.setInt(2, h.getIdTreino());
            
            if (h.getDataExecucao() != null) {
                ps.setTimestamp(3, Timestamp.valueOf(h.getDataExecucao()));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            
            // Convert duracao from HH:MM:SS string to minutes (INTEGER)
            if (h.getDuracao() != null && !h.getDuracao().isEmpty()) {
                Integer minutos = converterDuracaoParaMinutos(h.getDuracao());
                ps.setInt(4, minutos);
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            
            if (h.getObservacoes() != null) {
                ps.setString(5, h.getObservacoes());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    h.setIdHistorico(rs.getInt("id_historico"));
                }
            }
        }
        return h;
    }
    
    // Helper method to convert HH:MM:SS to minutes
    private Integer converterDuracaoParaMinutos(String duracao) {
        try {
            String[] partes = duracao.split(":");
            return switch (partes.length) {
                case 3 -> {
                    int horas = Integer.parseInt(partes[0]);
                    int minutos = Integer.parseInt(partes[1]);
                    int segundos = Integer.parseInt(partes[2]);
                    yield (horas * 60) + minutos + (segundos > 0 ? 1 : 0); // Round up if there are seconds
                }
                case 2 -> {
                    int mins = Integer.parseInt(partes[0]);
                    int segs = Integer.parseInt(partes[1]);
                    yield mins + (segs > 0 ? 1 : 0);
                }
                default -> Integer.valueOf(duracao); // If it's just a number, assume it's already in minutes
            };
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Erro ao converter duração
            return 0; // Default to 0 if parsing fails
        }
    }

    public HistoricoTreino buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM public.Historico_Treino WHERE id_historico = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public List<HistoricoTreino> listarTodos() throws SQLException {
        String sql = "SELECT * FROM public.Historico_Treino ORDER BY id_historico";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<HistoricoTreino> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean atualizar(HistoricoTreino h) throws SQLException {
        if (h.getIdHistorico() == null) throw new IllegalArgumentException("idHistorico required for atualizar");
        String sql = "UPDATE public.Historico_Treino SET id_usuario=?, id_treino=?, data_execucao=?, duracao=?, observacoes=? WHERE id_historico=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, h.getIdUsuario());
            ps.setInt(2, h.getIdTreino());
            if (h.getDataExecucao() != null) ps.setTimestamp(3, Timestamp.valueOf(h.getDataExecucao())); else ps.setNull(3, Types.TIMESTAMP);
            
            // Convert duracao from HH:MM:SS string to minutes (INTEGER)
            if (h.getDuracao() != null && !h.getDuracao().isEmpty()) {
                Integer minutos = converterDuracaoParaMinutos(h.getDuracao());
                ps.setInt(4, minutos);
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            
            if (h.getObservacoes() != null) ps.setString(5, h.getObservacoes()); else ps.setNull(5, Types.VARCHAR);
            ps.setInt(6, h.getIdHistorico());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluirPorId(int id) throws SQLException {
        String sql = "DELETE FROM public.Historico_Treino WHERE id_historico = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<HistoricoTreino> buscarPorUsuarioId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM public.Historico_Treino WHERE id_usuario = ? ORDER BY data_execucao DESC";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<HistoricoTreino> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private HistoricoTreino map(ResultSet rs) throws SQLException {
        HistoricoTreino h = new HistoricoTreino();
        h.setIdHistorico(rs.getInt("id_historico"));
        h.setIdUsuario(rs.getInt("id_usuario"));
        h.setIdTreino(rs.getInt("id_treino"));
        
        Timestamp ts = rs.getTimestamp("data_execucao");
        if (ts != null) h.setDataExecucao(ts.toLocalDateTime());
        
        // Read duracao as INTEGER (minutes) and convert to display string
        int duracaoMinutos = rs.getInt("duracao");
        if (!rs.wasNull()) {
            h.setDuracao(converterMinutosParaString(duracaoMinutos));
        }
        
        h.setObservacoes(rs.getString("observacoes"));
        return h;
    }
    
    // Helper method to convert minutes to readable string
    private String converterMinutosParaString(int minutos) {
        int horas = minutos / 60;
        int mins = minutos % 60;
        if (horas > 0) {
            return String.format("%d hora%s e %d min", horas, horas > 1 ? "s" : "", mins);
        } else {
            return String.format("%d min", mins);
        }
    }

    /**
     * Count total workouts for a user (for gamification)
     */
    public int contarTreinosPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM public.Historico_Treino WHERE id_usuario = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
                return 0;
            }
        }
    }

    /**
     * Get workout duration in minutes (for gamification XP calculation)
     */
    public Integer obterDuracaoEmMinutos(int idHistorico) throws SQLException {
        String sql = "SELECT duracao FROM public.Historico_Treino WHERE id_historico = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHistorico);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int minutos = rs.getInt("duracao");
                    return rs.wasNull() ? null : minutos;
                }
                return null;
            }
        }
    }
}
