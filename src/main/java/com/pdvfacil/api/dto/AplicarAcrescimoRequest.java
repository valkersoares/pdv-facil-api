package com.pdvfacil.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AplicarAcrescimoRequest {

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal valor;

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
