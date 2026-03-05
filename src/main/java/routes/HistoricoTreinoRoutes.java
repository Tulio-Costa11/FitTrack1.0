package routes;

import com.google.gson.Gson;
import controller.HistoricoTreinoController;
import model.HistoricoTreino;
import service.GamificationService;
import static spark.Spark.*;

public class HistoricoTreinoRoutes extends BaseRoutes<HistoricoTreino> {
    private final HistoricoTreinoController controller;
    private final GamificationService gamificationService;

    public HistoricoTreinoRoutes(Gson gson) {
        super(gson);
        this.controller = new HistoricoTreinoController();
        this.gamificationService = new GamificationService();
    }

    @Override
    protected String getBasePath() {
        return "historico-treino";
    }

    @Override
    protected HistoricoTreino criar(HistoricoTreino obj) throws Exception {
        HistoricoTreino historico = controller.criar(obj);
        
        // Concede XP por completar o treino
        try {
            Integer duracaoMin = extrairDuracaoMinutos(obj.getDuracao());
            gamificationService.adicionarXpPorTreino(obj.getIdUsuario(), duracaoMin);
            
            // Verifica e concede medalhas baseado em conquistas
            gamificationService.verificarEConcederMedalhas(obj.getIdUsuario());
        } catch (java.sql.SQLException e) {
            // Erro ao conceder XP ou medalhas - continua de qualquer forma
        }
        
        return historico;
    }

    @Override
    protected HistoricoTreino buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<HistoricoTreino> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, HistoricoTreino obj) throws Exception {
        obj.setIdHistorico(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        // Obtém detalhes do treino antes de deletar (para remover XP)
        try {
            HistoricoTreino historico = controller.buscarPorId(id);
            if (historico != null) {
                boolean deleted = controller.excluir(id);
                
                if (deleted) {
                    // Remove XP e revalida medalhas
                    Integer duracaoMin = extrairDuracaoMinutos(historico.getDuracao());
                    gamificationService.removerXpPorTreino(historico.getIdUsuario(), duracaoMin);
                    
                    // Revalida medalhas (remove se usuário não qualifica mais)
                    gamificationService.revalidarMedalhas(historico.getIdUsuario());
                }
                
                return deleted;
            }
        } catch (java.sql.SQLException e) {
            // Falha ao remover XP
        }
        
        return controller.excluir(id);
    }
    
    /**
     * Extract duration in minutes from duration string
     */
    private Integer extrairDuracaoMinutos(String duracao) {
        if (duracao == null || duracao.isEmpty()) return 0;
        
        try {
            // If format is "HH:MM:SS" (from frontend timer)
            if (duracao.contains(":")) {
                String[] parts = duracao.split(":");
                if (parts.length >= 3) {
                    int horas = Integer.parseInt(parts[0]);
                    int mins = Integer.parseInt(parts[1]);
                    return horas * 60 + mins;
                } else if (parts.length == 2) {
                    int mins = Integer.parseInt(parts[0]);
                    return mins;
                }
            }
            // If format is "X hora(s) e Y min" or "X min"
            else if (duracao.contains("hora")) {
                String[] parts = duracao.split(" ");
                int horas = Integer.parseInt(parts[0]);
                int mins = 0;
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].equals("e") && i + 1 < parts.length) {
                        mins = Integer.parseInt(parts[i + 1]);
                        break;
                    }
                }
                return horas * 60 + mins;
            } else if (duracao.contains("min")) {
                String[] parts = duracao.split(" ");
                return Integer.valueOf(parts[0]);
            }
            // Try to parse as plain number
            return Integer.valueOf(duracao);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Erro ao fazer parse da duração
            return 0;
        }
    }

    @Override
    protected Class<HistoricoTreino> getGenericType() {
        return HistoricoTreino.class;
    }

    @Override
    public void configurar() {
        // Registra rotas específicas ANTES de super.configurar()
        path("/" + getBasePath(), () -> {
            // Buscar histórico do usuário logado (seguro)
            get("/usuario", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.buscarPorUsuarioId(idUsuario));
                } catch (java.sql.SQLException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar histórico do usuário: " + e.getMessage());
                }
            });
        });

        // Registra as rotas CRUD básicas APÓS as rotas específicas
        super.configurar();
    }
}

