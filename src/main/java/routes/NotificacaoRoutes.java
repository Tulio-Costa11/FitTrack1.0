package routes;

import com.google.gson.Gson;
import controller.NotificacaoController;
import model.Notificacao;
import static spark.Spark.*;

public class NotificacaoRoutes extends BaseRoutes<Notificacao> {
    private final NotificacaoController controller;

    public NotificacaoRoutes(Gson gson) {
        super(gson);
        this.controller = new NotificacaoController();
    }

    @Override
    protected String getBasePath() {
        return "notificacoes";
    }

    @Override
    protected Notificacao criar(Notificacao obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Notificacao buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Notificacao> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Notificacao obj) throws Exception {
        obj.setIdNotificacao(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Notificacao> getGenericType() {
        return Notificacao.class;
    }

    @Override
    public void configurar() {
        // Registra rotas específicas ANTES de super.configurar()
        path("/" + getBasePath(), () -> {
            // Buscar notificações do usuário logado (seguro)
            get("", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.buscarPorUsuarioId(idUsuario));
                } catch (java.sql.SQLException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar notificações: " + e.getMessage());
                }
            });

            // Contar notificações não lidas do usuário logado (seguro)
            get("/nao-lidas", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.contarNaoLidas(idUsuario));
                } catch (java.sql.SQLException e) {
                    res.status(500);
                    return gson.toJson("Erro ao contar notificações: " + e.getMessage());
                }
            });

            // Marcar notificação como lida
            put("/:id/marcar-lida", (req, res) -> {
                res.type("application/json");
                try {
                    int id = Integer.parseInt(req.params(":id"));
                    boolean sucesso = controller.marcarComoLida(id);
                    if (sucesso) {
                        return gson.toJson("Notificação marcada como lida");
                    } else {
                        res.status(404);
                        return gson.toJson("Notificação não encontrada");
                    }
                } catch (NumberFormatException e) {
                    res.status(400);
                    return gson.toJson("ID inválido");
                } catch (java.sql.SQLException e) {
                    res.status(500);
                    return gson.toJson("Erro ao marcar como lida: " + e.getMessage());
                }
            });

            // Marcar todas como lidas do usuário logado (seguro)
            put("/marcar-todas-lidas", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    controller.marcarTodasComoLidas(idUsuario);
                    return gson.toJson("Todas as notificações marcadas como lidas");
                } catch (java.sql.SQLException e) {
                    res.status(500);
                    return gson.toJson("Erro ao marcar todas como lidas: " + e.getMessage());
                }
            });
        });

        // Registra as rotas CRUD básicas APÓS as rotas específicas
        super.configurar();
    }
}
