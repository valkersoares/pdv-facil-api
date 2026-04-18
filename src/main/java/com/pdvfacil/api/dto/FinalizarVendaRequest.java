package com.pdvfacil.api.dto;

import com.pdvfacil.api.enumerator.FormaPagamento;
import jakarta.validation.constraints.NotNull;

public class FinalizarVendaRequest {

    @NotNull
    private FormaPagamento formaPagamento;

    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
}
