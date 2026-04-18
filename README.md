# PDV Fácil API

API desenvolvida em Spring Boot para o projeto acadêmico **Sistema de Ponto de Venda (PDV Fácil)**.

## Objetivo
Estruturar um sistema de vendas para pequenos comércios, permitindo:
- abertura e fechamento de caixa;
- venda de produtos;
- controle automático de estoque;
- descontos e acréscimos;
- múltiplas formas de pagamento;
- emissão de cupom não fiscal.

## Tecnologias
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- JUnit 5 e Mockito

## Como executar
```bash
mvn spring-boot:run
```

## Console H2
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:pdvfacil`
- Usuário: `sa`
- Senha: em branco

## Endpoints principais

### Produtos
- `POST /api/produtos`
- `GET /api/produtos`
- `GET /api/produtos/{id}`
- `GET /api/produtos/codigo-barras/{codigoBarras}`
- `GET /api/produtos/buscar?nome=arroz`
- `PUT /api/produtos/{id}`
- `DELETE /api/produtos/{id}`

### Vendedores
- `POST /api/vendedores`
- `GET /api/vendedores`
- `GET /api/vendedores/{id}`

### Caixas
- `POST /api/caixas/abrir`
- `PUT /api/caixas/{id}/fechar`
- `GET /api/caixas/{id}/fechamento`

### Vendas
- `POST /api/vendas`
- `POST /api/vendas/{id}/itens`
- `DELETE /api/vendas/{id}/itens/{itemId}`
- `PUT /api/vendas/{id}/desconto`
- `PUT /api/vendas/{id}/acrescimo`
- `PUT /api/vendas/{id}/finalizar`
- `GET /api/vendas/{id}`
- `GET /api/vendas/{id}/cupom`

## Regras de negócio implementadas
1. Uma venda só pode ser finalizada se o valor total for maior que zero.
2. O caixa deve ser aberto com fundo de reserva obrigatório.
3. Descontos acima de 15% exigem autorização de gerente.
4. Não é permitido vender produto com estoque zerado ou insuficiente.
5. Cada venda fica vinculada a um vendedor responsável.

## Exemplos de JSON

### Cadastrar produto
```json
{
  "nome": "Arroz 1kg",
  "codigoBarras": "789000000001",
  "preco": 7.50,
  "quantidadeEstoque": 50
}
```

### Abrir caixa
```json
{
  "vendedorId": 1,
  "fundoReserva": 100.00
}
```

### Criar venda
```json
{
  "caixaId": 1,
  "vendedorId": 2
}
```

### Adicionar item
```json
{
  "produtoId": 1,
  "quantidade": 2,
  "desconto": 0,
  "acrescimo": 0
}
```

### Aplicar desconto
```json
{
  "valor": 10.00,
  "vendedorAutorizadorId": 1
}
```

### Finalizar venda
```json
{
  "formaPagamento": "PIX"
}
```
