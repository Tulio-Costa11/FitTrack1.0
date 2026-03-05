package model;

import java.time.LocalDateTime;

public class Medidas {
    private Integer idMedida;
    private Integer idUsuario;
    private Double peso;
    private Double imc;
    private Double cintura;
    private Double peito;
    private Double biceps;
    private LocalDateTime dataRegistro;

    public Integer getIdMedida() { return idMedida; }
    public void setIdMedida(Integer idMedida) { this.idMedida = idMedida; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }

    public Double getImc() { return imc; }
    public void setImc(Double imc) { this.imc = imc; }

    public Double getCintura() { return cintura; }
    public void setCintura(Double cintura) { this.cintura = cintura; }

    public Double getPeito() { return peito; }
    public void setPeito(Double peito) { this.peito = peito; }

    public Double getBiceps() { return biceps; }
    public void setBiceps(Double biceps) { this.biceps = biceps; }

    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDateTime dataRegistro) { this.dataRegistro = dataRegistro; }
}
