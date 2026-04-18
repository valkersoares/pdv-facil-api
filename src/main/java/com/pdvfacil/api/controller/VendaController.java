package com.pdvfacil.api.controller;

import com.pdvfacil.api.dto.*;
import com.pdvfacil.api.entities.Venda;
import com.pdvfacil.api.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Venda criar(@Valid @RequestBody CriarVendaRequest requisicao) {
        return vendaService.criar(requisicao);
    }

    @PostMapping("/{id}/itens")
    public Venda adicionarItem(@PathVariable Long id, @Valid @RequestBody AdicionarItemVendaRequest requisicao) {
        return vendaService.adicionarItem(id, requisicao);
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public Venda removerItem(@PathVariable Long id, @PathVariable Long itemId) {
        return vendaService.removerItem(id, itemId);
    }

    @PutMapping("/{id}/desconto")
    public Venda aplicarDesconto(@PathVariable Long id, @Valid @RequestBody AplicarDescontoRequest requisicao) {
        return vendaService.aplicarDesconto(id, requisicao);
    }

    @PutMapping("/{id}/acrescimo")
    public Venda aplicarAcrescimo(@PathVariable Long id, @Valid @RequestBody AplicarAcrescimoRequest requisicao) {
        return vendaService.aplicarAcrescimo(id, requisicao);
    }

    @PutMapping("/{id}/finalizar")
    public Venda finalizar(@PathVariable Long id, @Valid @RequestBody FinalizarVendaRequest requisicao) {
        return vendaService.finalizar(id, requisicao);
    }

    @GetMapping("/{id}")
    public Venda buscarPorId(@PathVariable Long id) {
        return vendaService.buscarPorId(id);
    }

    @GetMapping("/{id}/cupom")
    public Map<String, Object> emitirCupom(@PathVariable Long id) {
        return vendaService.emitirCupom(id);
    }
}
