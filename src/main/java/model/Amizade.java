package model;

import java.time.LocalDateTime;

public class Amizade {
    private Integer idAmizade;
    private Integer idUsuario1;
    private Integer idUsuario2;
    private String status; // pendente, aceito, bloqueado
    private LocalDateTime dataSolicitacao;

    public Integer getIdAmizade() { return idAmizade; }
    public void setIdAmizade(Integer idAmizade) { this.idAmizade = idAmizade; }

    public Integer getIdUsuario1() { return idUsuario1; }
    public void setIdUsuario1(Integer idUsuario1) { this.idUsuario1 = idUsuario1; }

    public Integer getIdUsuario2() { return idUsuario2; }
    public void setIdUsuario2(Integer idUsuario2) { this.idUsuario2 = idUsuario2; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }
}
