package model;

public class TreinoExercicio {
    private Integer idTreinoExercicio;
    private Integer idTreino;
    private Integer idExercicio;
    private String nomeExercicio;
    private Integer series;
    private Integer repeticoes;
    private Double carga;
    private String tempoExecucao; // store interval as ISO string

    public Integer getIdTreinoExercicio() { return idTreinoExercicio; }
    public void setIdTreinoExercicio(Integer idTreinoExercicio) { this.idTreinoExercicio = idTreinoExercicio; }

    public Integer getIdTreino() { return idTreino; }
    public void setIdTreino(Integer idTreino) { this.idTreino = idTreino; }

    public Integer getIdExercicio() { return idExercicio; }
    public void setIdExercicio(Integer idExercicio) { this.idExercicio = idExercicio; }

    public String getNomeExercicio() { return nomeExercicio; }
    public void setNomeExercicio(String nomeExercicio) { this.nomeExercicio = nomeExercicio; }

    public Integer getSeries() { return series; }
    public void setSeries(Integer series) { this.series = series; }

    public Integer getRepeticoes() { return repeticoes; }
    public void setRepeticoes(Integer repeticoes) { this.repeticoes = repeticoes; }

    public Double getCarga() { return carga; }
    public void setCarga(Double carga) { this.carga = carga; }

    public String getTempoExecucao() { return tempoExecucao; }
    public void setTempoExecucao(String tempoExecucao) { this.tempoExecucao = tempoExecucao; }
}

