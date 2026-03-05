package routes;

import com.google.gson.Gson;
import controller.UsuarioController;
import model.Usuario;

import java.sql.SQLException;
import static spark.Spark.*;

public class UsuarioRoutes extends BaseRoutes<Usuario> {
    private final UsuarioController controller;

    public UsuarioRoutes(Gson gson) {
        super(gson);
        this.controller = new UsuarioController();
    }

    @Override
    protected String getBasePath() {
        return "usuarios";
    }

    @Override
    protected Usuario criar(Usuario obj) throws Exception {
        return controller.criar(obj);
    }

    @Override
    protected Usuario buscarPorId(int id) throws Exception {
        return controller.buscarPorId(id);
    }

    @Override
    protected java.util.List<Usuario> listarTodos() throws Exception {
        return controller.listarTodos();
    }

    @Override
    protected boolean atualizar(int id, Usuario obj) throws Exception {
        obj.setIdUsuario(id);
        return controller.atualizar(obj);
    }

    @Override
    protected boolean excluir(int id) throws Exception {
        return controller.excluir(id);
    }

    @Override
    protected Class<Usuario> getGenericType() {
        return Usuario.class;
    }

    // 🔐 Rota adicional de login e busca
    @Override
    public void configurar() {
        // ⚠️ IMPORTANTE: Registra rotas específicas ANTES de super.configurar()
        // para evitar que o padrão genérico /:id capture "search" como um ID
        path("/" + getBasePath(), () -> {
            post("/login", (req, res) -> {
                res.type("application/json");
                try {
                    Usuario dados = gson.fromJson(req.body(), Usuario.class);
                    Usuario logado = controller.login(dados.getEmail(), dados.getSenhaHash());
                    if (logado == null) {
                        res.status(401);
                        return gson.toJson("Email ou senha inválidos");
                    }
                    // 🔐 Cria sessão segura
                    req.session(true).attribute("userId", logado.getIdUsuario());
                    return gson.toJson(logado);
                } catch (NumberFormatException nfe) {
                    res.status(400);
                    return gson.toJson("Erro de formatação: " + nfe.getMessage());
                } catch (RuntimeException e) {
                    res.status(500);
                    return gson.toJson("Erro ao processar login: " + e.getMessage());
                }
            });

            post("/logout", (req, res) -> {
                res.type("application/json");
                req.session().invalidate();
                return gson.toJson("Logout realizado com sucesso");
            });

            // 🔐 Obter dados do usuário logado (seguro - não precisa de ID na URL)
            get("/me", (req, res) -> {
                res.type("application/json");
                try {
                    Object userIdObj = req.session().attribute("userId");
                    if (userIdObj == null) {
                        res.status(401);
                        return gson.toJson("Não autenticado");
                    }
                    Integer userId = (Integer) userIdObj;
                    Usuario usuario = controller.buscarPorId(userId);
                    if (usuario == null) {
                        res.status(404);
                        return gson.toJson("Usuário não encontrado");
                    }
                    return gson.toJson(usuario);
                } catch (SQLException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar usuário: " + e.getMessage());
                }
            });

            get("/search", (req, res) -> {
                res.type("application/json");
                try {
                    String nome = req.queryParams("nome");
                    if (nome == null || nome.trim().isEmpty()) {
                        res.status(400);
                        return gson.toJson("Parâmetro 'nome' é obrigatório");
                    }
                    java.util.List<Usuario> resultados = controller.buscarPorNome(nome);
                    return gson.toJson(resultados);
                } catch (SQLException | NumberFormatException e) {
                    res.status(500);
                    return gson.toJson("Erro ao buscar usuários: " + e.getMessage());
                }
            });
        });

        // 🌐 Rota pública para buscar dados de usuário (sem autenticação)
        get("/usuarios/publico/:id", (req, res) -> {
            res.type("application/json");
            try {
                int id = Integer.parseInt(req.params(":id"));
                Usuario usuario = controller.buscarPorId(id);
                if (usuario == null) {
                    res.status(404);
                    return gson.toJson("Usuário não encontrado");
                }
                // Retorna apenas dados públicos (sem senha)
                return gson.toJson(usuario);
            } catch (SQLException e) {
                res.status(500);
                return gson.toJson("Erro ao buscar usuário: " + e.getMessage());
            }
        });

        // ⚙️ Registra as rotas CRUD básicas APÓS as rotas específicas
        super.configurar();
    }
}
