package controller;

import service.GamificationService;
import dao.UsuarioDAO;
import dao.MedalhaDAO;
import dao.UsuarioMedalhaDAO;
import model.Usuario;
import model.Medalha;
import model.UsuarioMedalha;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class GamificacaoController {
    private final GamificationService service = new GamificationService();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MedalhaDAO medalhaDAO = new MedalhaDAO();
    private final UsuarioMedalhaDAO usuarioMedalhaDAO = new UsuarioMedalhaDAO();

    /**
     * Atualiza XP, nível e medalhas do usuário
     */
    public void atualizarGamificacao(int idUsuario) throws SQLException {
        // Trigger medal check
        service.verificarEConcederMedalhas(idUsuario);
    }

    /**
     * Retorna medalhas do usuário com status de desbloqueio
     */
    public Map<String, Object> getMedalhasUsuario(int idUsuario) throws SQLException {
        List<Medalha> todasMedalhas = medalhaDAO.listarTodos();
        List<UsuarioMedalha> medalhasUsuario = usuarioMedalhaDAO.buscarPorUsuarioId(idUsuario);
        
        // Filter out medals with IDs >= 30 which are orphan records (don't exist in medalha table)
        List<Medalha> medalhasValidas = todasMedalhas.stream()
            .filter(m -> m.getIdMedalha() != null && m.getIdMedalha() < 30)
            .collect(Collectors.toList());
        

        
        Set<Integer> idsDesbloqueados = medalhasUsuario.stream()
            .map(UsuarioMedalha::getIdMedalha)
            .collect(Collectors.toSet());
        

        
        List<Map<String, Object>> medalhasComStatus = medalhasValidas.stream()
            .map(m -> {
                Map<String, Object> medalha = new HashMap<>();
                medalha.put("idMedalha", m.getIdMedalha());
                medalha.put("nome", m.getNome());
                medalha.put("descricao", m.getDescricao());
                medalha.put("icone", m.getIcone() != null ? m.getIcone() : "🏆");
                Integer xpVal = m.getXpValor();
                medalha.put("xpValor", xpVal == null ? 0 : xpVal);
                boolean desbloqueado = idsDesbloqueados.contains(m.getIdMedalha());
                medalha.put("desbloqueado", desbloqueado);

                
                // Adiciona data de conquista se desbloqueada
                if (idsDesbloqueados.contains(m.getIdMedalha())) {
                    medalhasUsuario.stream()
                        .filter(um -> um.getIdMedalha().equals(m.getIdMedalha()))
                        .findFirst()
                        .ifPresent(um -> medalha.put("dataConquista", um.getDataConquista()));
                }
                return medalha;
            })
            .collect(Collectors.toList());
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("medalhas", medalhasComStatus);
        resultado.put("totalMedalhas", medalhasValidas.size());
        resultado.put("medalhasDesbloqueadas", idsDesbloqueados.size());
        
        return resultado;
    }

    /**
     * Retorna o ranking global (top N usuários)
     */
    public List<Map<String, Object>> getRankingGlobal(int limite) throws SQLException {
        List<Usuario> todosUsuarios = usuarioDAO.listarTodos();
        
        // Ordena por XP decrescente
        todosUsuarios.sort((u1, u2) -> {
            int xp1 = Objects.requireNonNullElse(u1.getXp(), 0);
            int xp2 = Objects.requireNonNullElse(u2.getXp(), 0);
            return Integer.compare(xp2, xp1);
        });
        
        // Pega apenas os top N
        if (limite > 0 && todosUsuarios.size() > limite) {
            todosUsuarios = todosUsuarios.subList(0, limite);
        }
        
        // Adiciona informações do usuário
        List<Map<String, Object>> resultado = new ArrayList<>();
        int posicao = 1;
        for (Usuario usuario : todosUsuarios) {
            Map<String, Object> item = new HashMap<>();
            item.put("posicao", posicao++);
            item.put("idUsuario", usuario.getIdUsuario());
            item.put("nome", usuario.getNome());
            item.put("nivel", usuario.getNivel());
            Integer xp = usuario.getXp();
            item.put("xp", xp != null ? xp : 0);
            item.put("fotoPerfil", usuario.getFotoPerfil());
            resultado.add(item);
        }
        
        return resultado;
    }
}
