package controller;

import dao.UsuarioDAO;
import model.Usuario;

import java.sql.SQLException;
import java.util.List;

// IMPORTAÇÃO DO BCRYPT para hash de senhas
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioController {
    private final UsuarioDAO dao = new UsuarioDAO();

    private static class HashUtil {

        public static String hash(String senha) {
            return BCrypt.hashpw(senha, BCrypt.gensalt());
        }

        public static boolean verificar(String senhaDigitada, String hashBanco) {
            return BCrypt.checkpw(senhaDigitada, hashBanco);
        }
    }

    // Criar usuário com a senha já hasheada
    public Usuario criar(Usuario u) throws SQLException {
        String hash = HashUtil.hash(u.getSenhaHash()); // senha pura → hash
        u.setSenhaHash(hash);
        return dao.inserir(u);
    }

    public Usuario buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public List<Usuario> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public boolean atualizar(Usuario u) throws SQLException {
        // Se veio senha nova → fazer hash
        if (u.getSenhaHash() != null && !u.getSenhaHash().trim().isEmpty()) {
            String hash = HashUtil.hash(u.getSenhaHash());
            u.setSenhaHash(hash);
        }
        return dao.atualizar(u);
    }

    public boolean excluir(int id) throws SQLException {
        return dao.excluirPorId(id);
    }

    // LOGIN com hash
    public Usuario login(String email, String senhaDigitada) throws SQLException {
        Usuario u = dao.buscarPorEmail(email);

        if (u == null) return null;

        // verifica hash
        if (HashUtil.verificar(senhaDigitada, u.getSenhaHash())) {
            return u; // login OK
        }

        return null; // senha incorreta
    }

    public List<Usuario> buscarPorNome(String nome) throws SQLException {
        return dao.buscarPorNome(nome);
    }
}
