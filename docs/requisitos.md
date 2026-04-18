# Requisitos do Projeto PDV Fácil

## Requisitos funcionais
- RF01: Registrar a venda de um produto reduzindo sua quantidade no estoque.
- RF02: Permitir o cancelamento de itens antes da finalização da venda.
- RF03: Gerar relatório de fechamento de caixa detalhando as formas de pagamento.
- RF04: Bloquear vendas de produtos com saldo de estoque zerado.
- RF05: Identificar o vendedor responsável por cada operação.

## Regras de negócio
1. Uma venda só pode ser finalizada se o valor total for maior que zero.
2. O caixa deve ser aberto com um valor de fundo de reserva obrigatório.
3. Descontos acima de 15% exigem autorização de um perfil de gerente.
