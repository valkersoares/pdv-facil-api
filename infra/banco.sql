-- Script de apoio para documentação do banco do projeto PDV Fácil
-- O projeto principal usa H2 em memória para facilitar testes e execução.

CREATE TABLE produto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    codigo_barras VARCHAR(255) NOT NULL UNIQUE,
    preco DECIMAL(12,2) NOT NULL,
    quantidade_estoque INT NOT NULL,
    ativo BOOLEAN NOT NULL
);

CREATE TABLE vendedor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    matricula VARCHAR(255) NOT NULL UNIQUE,
    perfil VARCHAR(20) NOT NULL
);
