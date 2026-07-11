-- Schema de referencia do projeto i-compras (um banco por microsserviço).
-- Espelha database/init/01-schema.sql, que e o script realmente executado pelo
-- entrypoint do postgres no primeiro boot. Mantenha os dois em sincronia.
--
-- Chaves primárias sao bigserial (nao serial) porque as entidades declaram
-- "Long codigo"; com serial (int4) o Hibernate falha em ddl-auto=validate.
-- clientes.cpf e varchar(11) e nao char(11) pelo mesmo motivo (@Column length=11).
--
-- Os \connect sao necessarios: sem eles as tabelas seriam criadas no banco
-- corrente, e nao nos bancos recem-criados. Rode com psql.

create database icomprasprodutos;
\connect icomprasprodutos

create table produtos (
                          codigo bigserial not null primary key,
                          nome varchar(100) not null,
                          valor_unitario decimal(16,2) not null
);



create database icomprasclientes;
\connect icomprasclientes

create table clientes (
                          codigo bigserial not null primary key,
                          nome varchar(150) not null,
                          cpf varchar(11) not null,
                          logradouro varchar(100),
                          numero varchar(10),
                          bairro varchar(100),
                          email varchar(150),
                          telefone varchar(20)
);



create database icompraspedidos;
\connect icompraspedidos

create table pedido (
                        codigo bigserial not null primary key,
                        codigo_cliente bigint not null,
                        data_pedido timestamp not null default now(),
                        chave_pagamento text,
                        observacoes text,
                        status varchar(20) check(
                            status in ('REALIZADO', 'PAGO', 'FATURADO', 'ENVIADO','ERRO_PAGAMENTO', 'PREPARANDO_ENVIO')
                            ),
                        total decimal(16,2) not null,
                        codigo_rastreio varchar(255),
                        url_nf text
);
create table item_pedido (
                             codigo bigserial not null primary key,
                             codigo_pedido bigint not null references pedido (codigo),
                             codigo_produto bigint not null,
                             quantidade int not null,
                             valor_unitario decimal(16,2) not null
);
