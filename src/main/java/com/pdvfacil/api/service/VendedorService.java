package com.pdvfacil.api.service;

import com.pdvfacil.api.dto.VendedorRequest;
import com.pdvfacil.api.entities.Vendedor;
import com.pdvfacil.api.exception.RecursoNaoEncontradoException;
import com.pdvfacil.api.repository.VendedorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VendedorService {

    private final VendedorRepository vendedorRepository;

    public VendedorService(VendedorRepository vendedorRepository) {
        this.vendedorRepository = vendedorRepository;
    }

    public Vendedor cadastrar(VendedorRequest requisicao) {
        Vendedor vendedor = new Vendedor();
        vendedor.setNome(requisicao.getNome());
        vendedor.setMatricula(requisicao.getMatricula());
        vendedor.setPerfil(requisicao.getPerfil());
        return vendedorRepository.save(vendedor);
    }

    public List<Vendedor> listar() {
        return vendedorRepository.findAll();
    }

    public Vendedor buscarPorId(Long id) {
        return vendedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vendedor não encontrado"));
    }
}
