package routes;

import com.google.gson.Gson;
import controller.AmizadeController;
import model.Amizade;
import static spark.Spark.*;

public class AmizadeRoutes extends BaseRoutes<Amizade> {
    private final AmizadeController controller;

    public AmizadeRoutes(Gson gson) {
        super(gson);
        this.controller = new AmizadeController();
    }

    @Override
    protected String getBasePath() {
        return "amizades";
    }

    @Override
    protected Amizade criar(Amizade obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Amizade buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Amizade> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Amizade obj) throws Exception {
        obj.setIdAmizade(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Amizade> getGenericType() {
        return Amizade.class;
    }

    // 📬 Adiciona novos endpoints para o sistema de convites de amizade
    @Override
    public void configurar() {
        // Registra rotas específicas ANTES de super.configurar()
        path("/" + getBasePath(), () -> {
            // 📬 Buscar solicitações pendentes do usuário logado (seguro)
            get("/solicitacoes", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.buscarSolicitacoesPendentes(idUsuario));
                } catch (java.sql.SQLException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar solicitações: " + e.getMessage());
                }
            });

            // 👥 Buscar amigos aceitos do usuário logado (seguro)
            get("/amigos", (req, res) -> {
                res.type("application/json");
                try {
                    Integer idUsuario = getUserIdFromSession(req);
                    if (idUsuario == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    return gson.toJson(controller.buscarAmigosAceitos(idUsuario));
                } catch (java.sql.SQLException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar amigos: " + e.getMessage());
                }
            });

            // ✅ Aceitar solicitação de amizade
            put("/aceitar/:idAmizade", (req, res) -> {
                res.type("application/json");
                try {
                    int idAmizade = Integer.parseInt(req.params(":idAmizade"));
                    boolean sucesso = controller.aceitarSolicitacao(idAmizade);
                    if (sucesso) {
                        return gson.toJson("Solicitação aceita com sucesso!");
                    } else {
                        res.status(404);
                        return gson.toJson("Solicitação não encontrada");
                    }
                } catch (NumberFormatException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao aceitar solicitação: " + e.getMessage());
                }
            });

            // ❌ Rejeitar solicitação de amizade
            delete("/rejeitar/:idAmizade", (req, res) -> {
                res.type("application/json");
                try {
                    int idAmizade = Integer.parseInt(req.params(":idAmizade"));
                    boolean sucesso = controller.rejeitarSolicitacao(idAmizade);
                    if (sucesso) {
                        return gson.toJson("Solicitação rejeitada!");
                    } else {
                        res.status(404);
                        return gson.toJson("Solicitação não encontrada");
                    }
                } catch (NumberFormatException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao rejeitar solicitação: " + e.getMessage());
                }
            });

            // 🔍 Verificar amizade entre dois usuários
            get("/verificar/:id1/:id2", (req, res) -> {
                res.type("application/json");
                try {
                    int id1 = Integer.parseInt(req.params(":id1"));
                    int id2 = Integer.parseInt(req.params(":id2"));
                    Amizade amizade = controller.verificarAmizade(id1, id2);
                    if (amizade != null) {
                        return gson.toJson(amizade);
                    } else {
                        return gson.toJson(null);
                    }
                } catch (NumberFormatException | NullPointerException e) {
                    res.status(500);
                    return gson.toJson("Erro ao verificar amizade: " + e.getMessage());
                }
            });

            // 📝 Enviar solicitação de amizade (POST)
            post("/solicitar", (req, res) -> {
                res.type("application/json");
                try {
                    // Esperado: {"idUsuario1": X, "idUsuario2": Y}
                    Amizade dados = gson.fromJson(req.body(), Amizade.class);
                    
                    // Validar que são usuários diferentes
                    if (dados.getIdUsuario1() == null || dados.getIdUsuario2() == null) {
                        res.status(400);
                        return gson.toJson("IDs de usuários são obrigatórios");
                    }
                    
                    if (dados.getIdUsuario1().equals(dados.getIdUsuario2())) {
                        res.status(400);
                        return gson.toJson("Você não pode enviar uma solicitação para si mesmo");
                    }

                    // Verificar se já existe amizade (em qualquer direção)
                    Amizade existente = controller.verificarAmizade(dados.getIdUsuario1(), dados.getIdUsuario2());
                    if (existente != null) {
                        res.status(409);
                        return gson.toJson("Amizade já existe com status: " + existente.getStatus());
                    }

                    // Criar solicitação com status "pendente" - MANTER A ORDEM ORIGINAL
                    // idUsuario1 = quem enviou, idUsuario2 = quem recebeu
                    dados.setStatus("pendente");
                    Amizade nova = controller.criar(dados);
                    return gson.toJson(nova);
                } catch (NumberFormatException | NullPointerException | com.google.gson.JsonSyntaxException e) {
                    res.status(500);
                    return gson.toJson("Erro ao enviar solicitação: " + e.getMessage());
                }
            });
        });

        // Registra as rotas CRUD básicas APÓS as rotas específicas
        super.configurar();
    }
}
