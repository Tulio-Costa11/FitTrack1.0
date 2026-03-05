package model;

public class Medalha {
    private Integer idMedalha;
    private String nome;
    private String descricao;
    private Integer xpValor;
    private String icone;

    public Integer getIdMedalha() { return idMedalha; }
    public void setIdMedalha(Integer idMedalha) { this.idMedalha = idMedalha; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Integer getXpValor() { return xpValor; }
    public void setXpValor(Integer xpValor) { this.xpValor = xpValor; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }
}
