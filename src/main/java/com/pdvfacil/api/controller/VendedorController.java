package com.pdvfacil.api.controller;

import com.pdvfacil.api.dto.VendedorRequest;
import com.pdvfacil.api.entities.Vendedor;
import com.pdvfacil.api.service.VendedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendedores")
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vendedor cadastrar(@Valid @RequestBody VendedorRequest requisicao) {
        return vendedorService.cadastrar(requisicao);
    }

    @GetMapping
    public List<Vendedor> listar() {
        return vendedorService.listar();
    }

    @GetMapping("/{id}")
    public Vendedor buscarPorId(@PathVariable Long id) {
        return vendedorService.buscarPorId(id);
    }
}
