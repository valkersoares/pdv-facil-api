package com.pdvfacil.api.entities;

import com.pdvfacil.api.enumerator.SituacaoCaixa;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "caixa")
public class Caixa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fundoReserva;

    @Column(nullable = false)
    private LocalDateTime dataHoraAbertura;

    private LocalDateTime dataHoraFechamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoCaixa situacao;

    @ManyToOne(optional = false)
    private Vendedor vendedorResponsavel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getFundoReserva() { return fundoReserva; }
    public void setFundoReserva(BigDecimal fundoReserva) { this.fundoReserva = fundoReserva; }
    public LocalDateTime getDataHoraAbertura() { return dataHoraAbertura; }
    public void setDataHoraAbertura(LocalDateTime dataHoraAbertura) { this.dataHoraAbertura = dataHoraAbertura; }
    public LocalDateTime getDataHoraFechamento() { return dataHoraFechamento; }
    public void setDataHoraFechamento(LocalDateTime dataHoraFechamento) { this.dataHoraFechamento = dataHoraFechamento; }
    public SituacaoCaixa getSituacao() { return situacao; }
    public void setSituacao(SituacaoCaixa situacao) { this.situacao = situacao; }
    public Vendedor getVendedorResponsavel() { return vendedorResponsavel; }
    public void setVendedorResponsavel(Vendedor vendedorResponsavel) { this.vendedorResponsavel = vendedorResponsavel; }
}
