package com.pdvfacil.api.service;

import com.pdvfacil.api.dto.AdicionarItemVendaRequest;
import com.pdvfacil.api.dto.AplicarDescontoRequest;
import com.pdvfacil.api.entities.Produto;
import com.pdvfacil.api.entities.Venda;
import com.pdvfacil.api.entities.Vendedor;
import com.pdvfacil.api.enumerator.PerfilUsuario;
import com.pdvfacil.api.enumerator.SituacaoVenda;
import com.pdvfacil.api.exception.RegraNegocioException;
import com.pdvfacil.api.repository.ItemVendaRepository;
import com.pdvfacil.api.repository.VendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;
    @Mock
    private ItemVendaRepository itemVendaRepository;
    @Mock
    private CaixaService caixaService;
    @Mock
    private VendedorService vendedorService;
    @Mock
    private ProdutoService produtoService;

    @InjectMocks
    private VendaService vendaService;

    private Venda venda;

    @BeforeEach
    void preparar() {
        venda = new Venda();
        venda.setId(1L);
        venda.setSituacao(SituacaoVenda.EM_ANDAMENTO);
        venda.setSubtotal(BigDecimal.ZERO);
        venda.setDesconto(BigDecimal.ZERO);
        venda.setAcrescimo(BigDecimal.ZERO);
        venda.setTotal(BigDecimal.ZERO);
    }

    @Test
    void deveBloquearDescontoMaiorQueQuinzePorCentoSemGerente() {
        venda.setSubtotal(new BigDecimal("100.00"));
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));

        Vendedor vendedor = new Vendedor();
        vendedor.setId(2L);
        vendedor.setPerfil(PerfilUsuario.VENDEDOR);
        when(vendedorService.buscarPorId(2L)).thenReturn(vendedor);

        AplicarDescontoRequest requisicao = new AplicarDescontoRequest();
        requisicao.setValor(new BigDecimal("20.00"));
        requisicao.setVendedorAutorizadorId(2L);

        assertThrows(RegraNegocioException.class, () -> vendaService.aplicarDesconto(1L, requisicao));
    }

    @Test
    void deveAdicionarItemEAtualizarTotal() {
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produto produto = new Produto();
        produto.setId(10L);
        produto.setNome("Arroz");
        produto.setPreco(new BigDecimal("10.00"));
        produto.setQuantidadeEstoque(10);
        when(produtoService.buscarPorId(10L)).thenReturn(produto);

        AdicionarItemVendaRequest requisicao = new AdicionarItemVendaRequest();
        requisicao.setProdutoId(10L);
        requisicao.setQuantidade(2);
        requisicao.setDesconto(BigDecimal.ZERO);
        requisicao.setAcrescimo(BigDecimal.ZERO);

        Venda resultado = vendaService.adicionarItem(1L, requisicao);

        assertEquals(new BigDecimal("20.00"), resultado.getTotal());
        verify(produtoService).reduzirEstoque(produto, 2);
    }
}
