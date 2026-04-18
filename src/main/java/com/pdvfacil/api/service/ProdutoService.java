package com.pdvfacil.api.service;

import com.pdvfacil.api.dto.ProdutoRequest;
import com.pdvfacil.api.entities.Produto;
import com.pdvfacil.api.exception.RecursoNaoEncontradoException;
import com.pdvfacil.api.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public Produto cadastrar(ProdutoRequest requisicao) {
        Produto produto = new Produto();
        produto.setNome(requisicao.getNome());
        produto.setCodigoBarras(requisicao.getCodigoBarras());
        produto.setPreco(requisicao.getPreco());
        produto.setQuantidadeEstoque(requisicao.getQuantidadeEstoque());
        produto.setAtivo(true);
        return produtoRepository.save(produto);
    }

    public List<Produto> listar() {
        return produtoRepository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado"));
    }

    public Produto buscarPorCodigoBarras(String codigoBarras) {
        return produtoRepository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado"));
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    public Produto atualizar(Long id, ProdutoRequest requisicao) {
        Produto produto = buscarPorId(id);
        produto.setNome(requisicao.getNome());
        produto.setCodigoBarras(requisicao.getCodigoBarras());
        produto.setPreco(requisicao.getPreco());
        produto.setQuantidadeEstoque(requisicao.getQuantidadeEstoque());
        return produtoRepository.save(produto);
    }

    public void remover(Long id) {
        Produto produto = buscarPorId(id);
        produtoRepository.delete(produto);
    }

    public void reduzirEstoque(Produto produto, Integer quantidade) {
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
        produtoRepository.save(produto);
    }

    public void devolverEstoque(Produto produto, Integer quantidade) {
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + quantidade);
        produtoRepository.save(produto);
    }
}
