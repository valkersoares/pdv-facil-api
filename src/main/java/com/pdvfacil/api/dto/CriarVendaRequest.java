package com.pdvfacil.api.dto;

import jakarta.validation.constraints.NotNull;

public class CriarVendaRequest {

    @NotNull
    private Long caixaId;

    @NotNull
    private Long vendedorId;

    public Long getCaixaId() { return caixaId; }
    public void setCaixaId(Long caixaId) { this.caixaId = caixaId; }
    public Long getVendedorId() { return vendedorId; }
    public void setVendedorId(Long vendedorId) { this.vendedorId = vendedorId; }
}
