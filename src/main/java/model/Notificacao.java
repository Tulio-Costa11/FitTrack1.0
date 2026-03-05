package model;

import java.time.LocalDateTime;

public class Notificacao {
    private Integer idNotificacao;
    private Integer idUsuario; // receiver
    private Integer idRemetente; // sender
    private String tipo; // "nudge", "amizade", "medalha", etc
    private String mensagem;
    private Boolean lida;
    private LocalDateTime dataCriacao;

    public Integer getIdNotificacao() { return idNotificacao; }
    public void setIdNotificacao(Integer idNotificacao) { this.idNotificacao = idNotificacao; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public Integer getIdRemetente() { return idRemetente; }
    public void setIdRemetente(Integer idRemetente) { this.idRemetente = idRemetente; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public Boolean getLida() { return lida; }
    public void setLida(Boolean lida) { this.lida = lida; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
}
