package br.com.overload.treinoservice.dto;

import br.com.overload.treinoservice.model.Treino;

import java.time.Instant;

public class TreinoResponseDTO {

    private Long id;
    private String nome;
    private Instant criadoEm;

    public TreinoResponseDTO() {
    }

    public TreinoResponseDTO(Long id, String nome, Instant criadoEm) {
        this.id = id;
        this.nome = nome;
        this.criadoEm = criadoEm;
    }

    public static TreinoResponseDTO fromEntity(Treino treino){
        return new TreinoResponseDTO(treino.getId(), treino.getNome(), treino.getCriadoEm());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }
}
