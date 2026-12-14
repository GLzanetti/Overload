package br.com.overload.treinoservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TreinoRequestDTO {

    @NotBlank
    @Size(max = 100)
    private String nome;

    public TreinoRequestDTO() {
    }

    public TreinoRequestDTO(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
