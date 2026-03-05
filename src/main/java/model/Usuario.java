package model;

public class Usuario {
    private Integer idUsuario;
    private String nome;
    private String email;
    private String senhaHash;
    private String fotoPerfil; // Profile picture file path or base64
    private Integer nivel; // Level starts at 0
    private Integer xp; // Experience points

    public Usuario() {}

    // Construtor auxiliar para login
    public Usuario(String email, String senhaHash) {
        this.email = email;
        this.senhaHash = senhaHash;
    }

    // Getters e Setters
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }

    public Integer getNivel() { return nivel; }
    public void setNivel(Integer nivel) { this.nivel = nivel; }

    public Integer getXp() { return xp; }
    public void setXp(Integer xp) { this.xp = xp; }
}
