package com.pdvfacil.api.service;

import com.pdvfacil.api.dto.*;
import com.pdvfacil.api.entities.*;
import com.pdvfacil.api.enumerator.PerfilUsuario;
import com.pdvfacil.api.enumerator.SituacaoCaixa;
import com.pdvfacil.api.enumerator.SituacaoVenda;
import com.pdvfacil.api.exception.RecursoNaoEncontradoException;
import com.pdvfacil.api.exception.RegraNegocioException;
import com.pdvfacil.api.repository.ItemVendaRepository;
import com.pdvfacil.api.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final CaixaService caixaService;
    private final VendedorService vendedorService;
    private final ProdutoService produtoService;

    public VendaService(VendaRepository vendaRepository,
                        ItemVendaRepository itemVendaRepository,
                        CaixaService caixaService,
                        VendedorService vendedorService,
                        ProdutoService produtoService) {
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.caixaService = caixaService;
        this.vendedorService = vendedorService;
        this.produtoService = produtoService;
    }

    public Venda criar(CriarVendaRequest requisicao) {
        Caixa caixa = caixaService.buscarPorId(requisicao.getCaixaId());
        if (caixa.getSituacao() != SituacaoCaixa.ABERTO) {
            throw new RegraNegocioException("Não é possível iniciar venda com caixa fechado");
        }

        Venda venda = new Venda();
        venda.setCaixa(caixa);
        venda.setVendedor(vendedorService.buscarPorId(requisicao.getVendedorId()));
        venda.setDataHora(LocalDateTime.now());
        venda.setSituacao(SituacaoVenda.EM_ANDAMENTO);
        venda.setSubtotal(BigDecimal.ZERO);
        venda.setDesconto(BigDecimal.ZERO);
        venda.setAcrescimo(BigDecimal.ZERO);
        venda.setTotal(BigDecimal.ZERO);
        return vendaRepository.save(venda);
    }

    @Transactional
    public Venda adicionarItem(Long vendaId, AdicionarItemVendaRequest requisicao) {
        Venda venda = buscarPorId(vendaId);
        validarVendaEmAndamento(venda);

        Produto produto = produtoService.buscarPorId(requisicao.getProdutoId());
        if (produto.getQuantidadeEstoque() <= 0 || produto.getQuantidadeEstoque() < requisicao.getQuantidade()) {
            throw new RegraNegocioException("Produto sem estoque suficiente para a venda");
        }

        ItemVenda itemVenda = new ItemVenda();
        itemVenda.setVenda(venda);
        itemVenda.setProduto(produto);
        itemVenda.setQuantidade(requisicao.getQuantidade());
        itemVenda.setPrecoUnitario(produto.getPreco());
        itemVenda.setDesconto(requisicao.getDesconto());
        itemVenda.setAcrescimo(requisicao.getAcrescimo());

        BigDecimal valorBruto = produto.getPreco().multiply(BigDecimal.valueOf(requisicao.getQuantidade()));
        BigDecimal valorTotal = valorBruto.subtract(requisicao.getDesconto()).add(requisicao.getAcrescimo());
        itemVenda.setValorTotal(valorTotal);

        venda.getItens().add(itemVenda);
        itemVendaRepository.save(itemVenda);
        produtoService.reduzirEstoque(produto, requisicao.getQuantidade());

        recalcularTotais(venda);
        return vendaRepository.save(venda);
    }

    @Transactional
    public Venda removerItem(Long vendaId, Long itemId) {
        Venda venda = buscarPorId(vendaId);
        validarVendaEmAndamento(venda);

        ItemVenda item = venda.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da venda não encontrado"));

        produtoService.devolverEstoque(item.getProduto(), item.getQuantidade());
        venda.getItens().remove(item);
        itemVendaRepository.delete(item);
        recalcularTotais(venda);
        return vendaRepository.save(venda);
    }

    public Venda aplicarDesconto(Long vendaId, AplicarDescontoRequest requisicao) {
        Venda venda = buscarPorId(vendaId);
        validarVendaEmAndamento(venda);

        if (venda.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("Não é possível aplicar desconto em venda sem itens");
        }

        BigDecimal percentual = requisicao.getValor()
                .divide(venda.getSubtotal(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        if (percentual.compareTo(BigDecimal.valueOf(15)) > 0) {
            Vendedor autorizador = vendedorService.buscarPorId(requisicao.getVendedorAutorizadorId());
            if (autorizador.getPerfil() != PerfilUsuario.GERENTE) {
                throw new RegraNegocioException("Descontos acima de 15% exigem autorização de gerente");
            }
        }

        venda.setDesconto(requisicao.getValor());
        recalcularTotais(venda);
        return vendaRepository.save(venda);
    }

    public Venda aplicarAcrescimo(Long vendaId, AplicarAcrescimoRequest requisicao) {
        Venda venda = buscarPorId(vendaId);
        validarVendaEmAndamento(venda);
        venda.setAcrescimo(requisicao.getValor());
        recalcularTotais(venda);
        return vendaRepository.save(venda);
    }

    public Venda finalizar(Long vendaId, FinalizarVendaRequest requisicao) {
        Venda venda = buscarPorId(vendaId);
        validarVendaEmAndamento(venda);

        if (venda.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("Uma venda só pode ser finalizada se o valor total for maior que zero");
        }

        venda.setFormaPagamento(requisicao.getFormaPagamento());
        venda.setSituacao(SituacaoVenda.FINALIZADA);
        return vendaRepository.save(venda);
    }

    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada"));
    }

    public Map<String, Object> emitirCupom(Long vendaId) {
        Venda venda = buscarPorId(vendaId);
        Map<String, Object> cupom = new HashMap<>();
        cupom.put("titulo", "CUPOM NÃO FISCAL");
        cupom.put("vendaId", venda.getId());
        cupom.put("dataHora", venda.getDataHora());
        cupom.put("vendedor", venda.getVendedor().getNome());
        cupom.put("formaPagamento", venda.getFormaPagamento());
        cupom.put("itens", venda.getItens().stream().map(item -> {
            Map<String, Object> linha = new HashMap<>();
            linha.put("produto", item.getProduto().getNome());
            linha.put("quantidade", item.getQuantidade());
            linha.put("precoUnitario", item.getPrecoUnitario());
            linha.put("valorTotal", item.getValorTotal());
            return linha;
        }).toList());
        cupom.put("subtotal", venda.getSubtotal());
        cupom.put("desconto", venda.getDesconto());
        cupom.put("acrescimo", venda.getAcrescimo());
        cupom.put("total", venda.getTotal());
        return cupom;
    }

    private void validarVendaEmAndamento(Venda venda) {
        if (venda.getSituacao() != SituacaoVenda.EM_ANDAMENTO) {
            throw new RegraNegocioException("A venda não está disponível para alteração");
        }
    }

    private void recalcularTotais(Venda venda) {
        BigDecimal subtotalItens = venda.getItens().stream()
                .map(ItemVenda::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDescontosItens = venda.getItens().stream()
                .map(ItemVenda::getDesconto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAcrescimosItens = venda.getItens().stream()
                .map(ItemVenda::getAcrescimo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal subtotalBruto = venda.getItens().stream()
                .map(item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        venda.setSubtotal(subtotalBruto.subtract(totalDescontosItens).add(totalAcrescimosItens));
        BigDecimal total = subtotalItens.subtract(venda.getDesconto()).add(venda.getAcrescimo());
        venda.setTotal(total.max(BigDecimal.ZERO));
    }
}
