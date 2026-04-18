package com.pdvfacil.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AberturaCaixaRequest {

    @NotNull
    private Long vendedorId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal fundoReserva;

    public Long getVendedorId() { return vendedorId; }
    public void setVendedorId(Long vendedorId) { this.vendedorId = vendedorId; }
    public BigDecimal getFundoReserva() { return fundoReserva; }
    public void setFundoReserva(BigDecimal fundoReserva) { this.fundoReserva = fundoReserva; }
}
