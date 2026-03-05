package service;

import dao.UsuarioDAO;
import dao.MedalhaDAO;
import dao.UsuarioMedalhaDAO;
import dao.HistoricoTreinoDAO;
import model.Usuario;
import model.Medalha;
import model.UsuarioMedalha;

import java.sql.SQLException;
import java.util.List;

/**
 * Serviço de lógica de gamificação
 * Gerencia cálculos de XP, progressão de níveis e concessão de medalhas
 */
public class GamificationService {
    
    private final UsuarioDAO usuarioDAO;
    private final MedalhaDAO medalhaDAO;
    private final UsuarioMedalhaDAO usuarioMedalhaDAO;
    private final HistoricoTreinoDAO historicoDAO;
    
    // Constantes de XP
    private static final int XP_PER_WORKOUT = 50;  // XP base por treino concluído
    private static final int XP_BONUS_LONG_WORKOUT = 25;  // Bônus para treinos > 60 min
    
    public GamificationService() {
        this.usuarioDAO = new UsuarioDAO();
        this.medalhaDAO = new MedalhaDAO();
        this.usuarioMedalhaDAO = new UsuarioMedalhaDAO();
        this.historicoDAO = new HistoricoTreinoDAO();
    }
    
    /**
     * Calcula XP necessário para um determinado nível
     * Fórmula: 100 + (nível * 50) + (nível² * 25)
     * Nível 1 = 100 XP
     * Nível 2 = 250 XP (100 + 100 + 50)
     * Nível 3 = 450 XP (100 + 150 + 225)
     * Nível 10 = 3100 XP
     */
    public int calcularXpParaNivel(int nivel) {
        if (nivel <= 0) return 0;
        return 100 + (nivel * 50) + (nivel * nivel * 25);
    }
    
    /**
     * Calcula qual nível o usuário deve ter baseado no XP total
     * Usuários começam no nível 1 com 0 XP
     */
    public int calcularNivelPorXp(int xpTotal) {
        int nivel = 1;  // Everyone starts at level 1
        int xpAcumulado = 0;
        
        while (xpAcumulado + calcularXpParaNivel(nivel) <= xpTotal) {
            xpAcumulado += calcularXpParaNivel(nivel);
            nivel++;
        }
        
        return nivel;
    }
    
    /**
     * Concede XP a um usuário por completar um treino
     * @param idUsuario ID do usuário
     * @param duracaoMinutos Duração do treino em minutos
     * @return Novo total de XP
     */
    public int adicionarXpPorTreino(int idUsuario, Integer duracaoMinutos) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) throw new SQLException("Usuário não encontrado");
        
        int xpGanho = XP_PER_WORKOUT;
        
        // Bônus para treinos longos
        if (duracaoMinutos != null && duracaoMinutos > 60) {
            xpGanho += XP_BONUS_LONG_WORKOUT;
        }
        
        return adicionarXp(idUsuario, xpGanho);
    }
    
    /**
     * Remove XP de um usuário (quando treino é deletado)
     * @param idUsuario ID do usuário
     * @param duracaoMinutos Duração do treino que foi deletado
     * @return Novo total de XP
     */
    public int removerXpPorTreino(int idUsuario, Integer duracaoMinutos) throws SQLException {
        int xpPerdido = XP_PER_WORKOUT;
        
        if (duracaoMinutos != null && duracaoMinutos > 60) {
            xpPerdido += XP_BONUS_LONG_WORKOUT;
        }
        
        return removerXp(idUsuario, xpPerdido);
    }
    
    /**
     * Adiciona XP ao usuário e recalcula o nível
     */
    public int adicionarXp(int idUsuario, int xpGanho) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) throw new SQLException("Usuário não encontrado");
        
        Integer xpInteger = usuario.getXp();
        int xpAtual = xpInteger == null ? 0 : xpInteger;
        
        int novoXp = xpAtual + xpGanho;
        int novoNivel = calcularNivelPorXp(novoXp);
        
        usuario.setXp(novoXp);
        usuario.setNivel(novoNivel);
        
        usuarioDAO.atualizarXpENivel(idUsuario, novoXp, novoNivel);
        
        // Verifica se desbloqueou novas medalhas
        verificarEConcederMedalhas(idUsuario);
        
        return novoXp;
    }
    
    /**
     * Remove XP do usuário (quando treino é deletado) e recalcula o nível
     */
    public int removerXp(int idUsuario, int xpPerdido) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) throw new SQLException("Usuário não encontrado");
        
        Integer xpInteger = usuario.getXp();
        int xpAtual = xpInteger == null ? 0 : xpInteger;
        int novoXp = Math.max(0, xpAtual - xpPerdido);  // Nunca fica negativo
        int novoNivel = calcularNivelPorXp(novoXp);
        
        usuario.setXp(novoXp);
        usuario.setNivel(novoNivel);
        
        usuarioDAO.atualizarXpENivel(idUsuario, novoXp, novoNivel);
        
        // Revalida medalhas (remove se não qualificar mais)
        revalidarMedalhas(idUsuario);
        
        return novoXp;
    }
    
    /**
     * Verifica se o usuário qualifica para medalhas e as concede
     * Funciona com medalhas existentes no banco de dados
     */
    public void verificarEConcederMedalhas(int idUsuario) throws SQLException {
        List<Medalha> todasMedalhas = medalhaDAO.listarTodos();
        List<UsuarioMedalha> medalhasUsuario = usuarioMedalhaDAO.buscarPorUsuarioId(idUsuario);
        
        // Obtém estatísticas do usuário
        int treinosTotais = historicoDAO.contarTreinosPorUsuario(idUsuario);
        
        for (Medalha medalha : todasMedalhas) {
            // Verifica se o usuário já tem essa medalha
            boolean jaTemMedalha = medalhasUsuario.stream()
                .anyMatch(um -> um.getIdMedalha().equals(medalha.getIdMedalha()));
            
            if (!jaTemMedalha) {
                // Verifica por nome da medalha se critério não funciona
                boolean qualifica = verificarQualificacaoMedalha(medalha, treinosTotais);
                
                if (qualifica) {
                    try {
                        // Verifica se medalha existe no banco antes de conceder
                        Medalha medalhaVerificada = medalhaDAO.buscarPorId(medalha.getIdMedalha());
                        if (medalhaVerificada == null) {
                            continue;
                        }
                        
                        // Concede a medalha
                        UsuarioMedalha novoUM = new UsuarioMedalha();
                        novoUM.setIdUsuario(idUsuario);
                        novoUM.setIdMedalha(medalha.getIdMedalha());
                        novoUM.setDataConquista(java.time.LocalDateTime.now());
                        usuarioMedalhaDAO.inserir(novoUM);
                        
                        // Concede XP da medalha (evita loop infinito)
                        Integer xpMedalhaInt = medalha.getXpValor();
                        int xpMedalha = xpMedalhaInt == null ? 0 : xpMedalhaInt;
                        if (xpMedalha > 0) {
                            // Adiciona XP sem verificar medalhas novamente
                            Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
                            if (usuario != null) {
                                Integer xpInteger = usuario.getXp();
                                int xpAtual = xpInteger == null ? 0 : xpInteger;
                                int novoXp = xpAtual + xpMedalha;
                                int novoNivel = calcularNivelPorXp(novoXp);
                                usuarioDAO.atualizarXpENivel(idUsuario, novoXp, novoNivel);
                            }
                        }
                    } catch (SQLException e) {
                        // Log error silently
                    }
                }
            }
        }
    }
    
    /**
     * Check if user qualifies for a medal based on medal name
     */
    private boolean verificarQualificacaoMedalha(Medalha medalha, int treinosTotais) {
        String nome = medalha.getNome();
        if (nome == null) return false;
        
        return switch (nome) {
            case "Primeira Passada" -> treinosTotais >= 1;
            case "Persistente" -> treinosTotais >= 10;
            case "Dedicado" -> treinosTotais >= 25;
            case "Campeão" -> treinosTotais >= 50;
            case "Lendário" -> treinosTotais >= 100;
            default -> false;
        };
    }
    

    
    /**
     * Revalida todas as medalhas (chamado quando treino é deletado)
     * Remove medalhas que o usuário não qualifica mais
     */
    public void revalidarMedalhas(int idUsuario) throws SQLException {
        List<UsuarioMedalha> medalhasUsuario = usuarioMedalhaDAO.buscarPorUsuarioId(idUsuario);
        int treinosTotais = historicoDAO.contarTreinosPorUsuario(idUsuario);
        
        for (UsuarioMedalha um : medalhasUsuario) {
            Medalha medalha = medalhaDAO.buscarPorId(um.getIdMedalha());
            
            if (medalha != null && !verificarQualificacaoMedalha(medalha, treinosTotais)) {
                // Usuário não qualifica mais, remove a medalha
                usuarioMedalhaDAO.excluirPorId(um.getIdUsuarioMedalha());
                
                // Remove XP da medalha também
                Integer xpMedalhaInt = medalha.getXpValor();
                int xpMedalha = xpMedalhaInt == null ? 0 : xpMedalhaInt;
                
                if (xpMedalha > 0) {
                    Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
                    if (usuario != null) {
                        Integer xpInteger = usuario.getXp();
                        int xpAtual = xpInteger == null ? 0 : xpInteger;
                        int novoXp = Math.max(0, xpAtual - xpMedalha); // Garante que XP não fica negativo
                        int novoNivel = calcularNivelPorXp(novoXp);
                        usuarioDAO.atualizarXpENivel(idUsuario, novoXp, novoNivel);
                    }
                }
            }
        }
    }
    
    /**
     * Obtém informações de progresso XP do usuário
     */
    public XpInfo obterInfoXp(int idUsuario) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) throw new SQLException("Usuário não encontrado");
        
        Integer xpInteger = usuario.getXp();
        int xpAtual = xpInteger == null ? 0 : xpInteger;
        Integer nivelInteger = usuario.getNivel();
        int nivelAtual = nivelInteger == null ? 0 : nivelInteger;
        
        int xpProximoNivel = calcularXpParaNivel(nivelAtual + 1);
        int xpNivelAtual = calcularXpParaNivel(nivelAtual);
        int xpNoNivel = xpAtual - xpNivelAtual;
        int xpNecessarioProximo = xpProximoNivel - xpNivelAtual;
        
        return new XpInfo(xpAtual, nivelAtual, xpNoNivel, xpNecessarioProximo, nivelAtual + 1);
    }
    
    /**
     * DTO para informações de XP
     */
    public static class XpInfo {
        public int xpTotal;
        public int nivelAtual;
        public int xpNoNivelAtual;
        public int xpNecessarioProximoNivel;
        public int proximoNivel;
        
        public XpInfo(int xpTotal, int nivelAtual, int xpNoNivelAtual, int xpNecessarioProximoNivel, int proximoNivel) {
            this.xpTotal = xpTotal;
            this.nivelAtual = nivelAtual;
            this.xpNoNivelAtual = xpNoNivelAtual;
            this.xpNecessarioProximoNivel = xpNecessarioProximoNivel;
            this.proximoNivel = proximoNivel;
        }
    }
}
