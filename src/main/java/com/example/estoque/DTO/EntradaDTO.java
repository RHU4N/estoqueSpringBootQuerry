package com.example.estoque.DTO;

public class EntradaDTO {
    private long idMaterial;
    private Integer quantidade;


    public EntradaDTO() {
    }

    public EntradaDTO(long idMaterial, Integer quantidade) {
        this.idMaterial = idMaterial;
        this.quantidade = quantidade;
    }

    public long getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(long idMaterial) {
        this.idMaterial = idMaterial;
    }


    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
