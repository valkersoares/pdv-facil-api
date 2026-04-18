package com.pdvfacil.api.service;

import com.pdvfacil.api.dto.AberturaCaixaRequest;
import com.pdvfacil.api.entities.Caixa;
import com.pdvfacil.api.entities.Venda;
import com.pdvfacil.api.enumerator.SituacaoCaixa;
import com.pdvfacil.api.enumerator.SituacaoVenda;
import com.pdvfacil.api.exception.RecursoNaoEncontradoException;
import com.pdvfacil.api.exception.RegraNegocioException;
import com.pdvfacil.api.repository.CaixaRepository;
import com.pdvfacil.api.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final VendedorService vendedorService;
    private final VendaRepository vendaRepository;

    public CaixaService(CaixaRepository caixaRepository, VendedorService vendedorService, VendaRepository vendaRepository) {
        this.caixaRepository = caixaRepository;
        this.vendedorService = vendedorService;
        this.vendaRepository = vendaRepository;
    }

    public Caixa abrir(AberturaCaixaRequest requisicao) {
        if (requisicao.getFundoReserva() == null || requisicao.getFundoReserva().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("O fundo de reserva é obrigatório e deve ser maior que zero");
        }

        Caixa caixa = new Caixa();
        caixa.setFundoReserva(requisicao.getFundoReserva());
        caixa.setDataHoraAbertura(LocalDateTime.now());
        caixa.setSituacao(SituacaoCaixa.ABERTO);
        caixa.setVendedorResponsavel(vendedorService.buscarPorId(requisicao.getVendedorId()));
        return caixaRepository.save(caixa);
    }

    public Caixa fechar(Long id) {
        Caixa caixa = buscarPorId(id);
        if (caixa.getSituacao() == SituacaoCaixa.FECHADO) {
            throw new RegraNegocioException("O caixa já está fechado");
        }
        caixa.setSituacao(SituacaoCaixa.FECHADO);
        caixa.setDataHoraFechamento(LocalDateTime.now());
        return caixaRepository.save(caixa);
    }

    public Caixa buscarPorId(Long id) {
        return caixaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Caixa não encontrado"));
    }

    public Map<String, Object> gerarFechamento(Long caixaId) {
        Caixa caixa = buscarPorId(caixaId);
        List<Venda> vendas = vendaRepository.findAll().stream()
                .filter(venda -> venda.getCaixa().getId().equals(caixaId))
                .filter(venda -> venda.getSituacao() == SituacaoVenda.FINALIZADA)
                .toList();

        BigDecimal totalDinheiro = somarPorForma(vendas, "DINHEIRO");
        BigDecimal totalPix = somarPorForma(vendas, "PIX");
        BigDecimal totalCartao = somarPorForma(vendas, "CARTAO");
        BigDecimal totalGeral = totalDinheiro.add(totalPix).add(totalCartao);

        Map<String, Object> relatorio = new HashMap<>();
        relatorio.put("caixaId", caixa.getId());
        relatorio.put("situacao", caixa.getSituacao());
        relatorio.put("fundoReserva", caixa.getFundoReserva());
        relatorio.put("dataHoraAbertura", caixa.getDataHoraAbertura());
        relatorio.put("dataHoraFechamento", caixa.getDataHoraFechamento());
        relatorio.put("totalDinheiro", totalDinheiro);
        relatorio.put("totalPix", totalPix);
        relatorio.put("totalCartao", totalCartao);
        relatorio.put("totalGeral", totalGeral);
        relatorio.put("quantidadeVendas", vendas.size());
        return relatorio;
    }

    private BigDecimal somarPorForma(List<Venda> vendas, String formaPagamento) {
        return vendas.stream()
                .filter(venda -> venda.getFormaPagamento() != null)
                .filter(venda -> venda.getFormaPagamento().name().equals(formaPagamento))
                .map(Venda::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
