package model;

import java.time.LocalDateTime;

public class Ranking {
    private Integer idRanking;
    private Integer idUsuario;
    private Integer pontuacao;
    private Integer posicao;
    private LocalDateTime dataAtualizacao;

    public Integer getIdRanking() { return idRanking; }
    public void setIdRanking(Integer idRanking) { this.idRanking = idRanking; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public Integer getPontuacao() { return pontuacao; }
    public void setPontuacao(Integer pontuacao) { this.pontuacao = pontuacao; }

    public Integer getPosicao() { return posicao; }
    public void setPosicao(Integer posicao) { this.posicao = posicao; }

    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}
