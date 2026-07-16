package io.icompras.pedidos.publisher.representation;

import io.icompras.pedidos.enums.StatusPedido;

import java.math.BigDecimal;
import java.util.List;

public record DetalhePedidoRepresentation(
        Long codigo,
        Long codigoCliente,
        String nome,
        String cpf,
        String logradouro,
        String numero,
        String bairro,
        String email,
        String telefone,
        String dataPedido,
        BigDecimal total,
        StatusPedido statusPedido,
        String urlNotaFiscal,
        String codigoRastreio,
        List<DetalheItemPedidoRepresentation> itens

) {
}
