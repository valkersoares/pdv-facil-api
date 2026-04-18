package com.pdvfacil.api.controller;

import com.pdvfacil.api.dto.AberturaCaixaRequest;
import com.pdvfacil.api.entities.Caixa;
import com.pdvfacil.api.service.CaixaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/caixas")
public class CaixaController {

    private final CaixaService caixaService;

    public CaixaController(CaixaService caixaService) {
        this.caixaService = caixaService;
    }

    @PostMapping("/abrir")
    @ResponseStatus(HttpStatus.CREATED)
    public Caixa abrir(@Valid @RequestBody AberturaCaixaRequest requisicao) {
        return caixaService.abrir(requisicao);
    }

    @PutMapping("/{id}/fechar")
    public Caixa fechar(@PathVariable Long id) {
        return caixaService.fechar(id);
    }

    @GetMapping("/{id}/fechamento")
    public Map<String, Object> gerarFechamento(@PathVariable Long id) {
        return caixaService.gerarFechamento(id);
    }
}
