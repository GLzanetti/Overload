package br.com.overload.treinoservice.dto;

import br.com.overload.treinoservice.constants.Mensagens;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TreinoRequestDTO {

    @NotBlank(message = Mensagens.NOME_OBRIGATORIO)
    @Size(max = 100, message = Mensagens.NOME_OBRIGATORIO_MAXIMO)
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
