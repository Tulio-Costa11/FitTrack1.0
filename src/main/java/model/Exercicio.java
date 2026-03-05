package model;

public class Exercicio {
    private Integer idExercicio;
    private String nome;
    private String descricao;
    private String grupoMuscular;
    private String nivel; // iniciante, intermediario, avancado

    public Integer getIdExercicio() { return idExercicio; }
    public void setIdExercicio(Integer idExercicio) { this.idExercicio = idExercicio; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getGrupoMuscular() { return grupoMuscular; }
    public void setGrupoMuscular(String grupoMuscular) { this.grupoMuscular = grupoMuscular; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
}
