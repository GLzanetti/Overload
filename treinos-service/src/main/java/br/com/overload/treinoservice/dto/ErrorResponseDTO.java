package br.com.overload.treinoservice.dto;

import java.time.Instant;

public class ErrorResponseDTO {

    private int status;
    private String mensagem;
    private String servico;
    private Instant timestamp;
    private String path;
    private String codigoErro;

    public ErrorResponseDTO() {    }

    public ErrorResponseDTO(int status, String mensagem, String servico, Instant timestamp, String path, String codigoErro) {
        this.status = status;
        this.mensagem = mensagem;
        this.servico = servico;
        this.timestamp = timestamp;
        this.path = path;
        this.codigoErro = codigoErro;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getServico() {
        return servico;
    }

    public void setServico(String servico) {
        this.servico = servico;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getCodigoErro() {
        return codigoErro;
    }

    public void setCodigoErro(String codigoErro) {
        this.codigoErro = codigoErro;
    }
}
