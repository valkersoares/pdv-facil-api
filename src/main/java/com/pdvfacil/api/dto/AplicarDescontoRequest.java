package com.pdvfacil.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AplicarDescontoRequest {

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal valor;

    @NotNull
    private Long vendedorAutorizadorId;

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public Long getVendedorAutorizadorId() { return vendedorAutorizadorId; }
    public void setVendedorAutorizadorId(Long vendedorAutorizadorId) { this.vendedorAutorizadorId = vendedorAutorizadorId; }
}
