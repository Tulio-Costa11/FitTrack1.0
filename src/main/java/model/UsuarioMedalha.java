package model;

import java.time.LocalDateTime;

public class UsuarioMedalha {
    private Integer idUsuarioMedalha;
    private Integer idUsuario;
    private Integer idMedalha;
    private LocalDateTime dataConquista;

    public Integer getIdUsuarioMedalha() { return idUsuarioMedalha; }
    public void setIdUsuarioMedalha(Integer idUsuarioMedalha) { this.idUsuarioMedalha = idUsuarioMedalha; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public Integer getIdMedalha() { return idMedalha; }
    public void setIdMedalha(Integer idMedalha) { this.idMedalha = idMedalha; }

    public LocalDateTime getDataConquista() { return dataConquista; }
    public void setDataConquista(LocalDateTime dataConquista) { this.dataConquista = dataConquista; }
}
