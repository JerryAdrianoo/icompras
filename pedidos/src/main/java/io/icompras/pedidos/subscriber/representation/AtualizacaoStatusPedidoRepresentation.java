package io.icompras.pedidos.subscriber.representation;

import io.icompras.pedidos.enums.StatusPedido;

public record AtualizacaoStatusPedidoRepresentation(Long codigo, StatusPedido status, String urlNotaFiscal, String codigoRastreio) {
}
