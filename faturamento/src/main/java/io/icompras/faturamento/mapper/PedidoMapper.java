package io.icompras.faturamento.mapper;

import io.icompras.faturamento.model.Cliente;
import io.icompras.faturamento.model.ItemPedido;
import io.icompras.faturamento.model.Pedido;
import io.icompras.faturamento.subscriber.representation.DetalheItemPedidoRepresentation;
import io.icompras.faturamento.subscriber.representation.DetalhePedidoRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapper {

    public Pedido map(DetalhePedidoRepresentation detalhePedidoRepresentation) {
        Cliente cliente = new Cliente(
                detalhePedidoRepresentation.nome(),
                detalhePedidoRepresentation.cpf(),
                detalhePedidoRepresentation.logradouro(),
                detalhePedidoRepresentation.numero(),
                detalhePedidoRepresentation.bairro(),
                detalhePedidoRepresentation.email(),
                detalhePedidoRepresentation.telefone()
        );

        List<ItemPedido> itens = detalhePedidoRepresentation.itens().stream().map(this::mapItem).toList();

        return new Pedido(detalhePedidoRepresentation.codigo(), cliente, detalhePedidoRepresentation.dataPedido(), detalhePedidoRepresentation.total(), itens);
    }

    private ItemPedido mapItem(DetalheItemPedidoRepresentation detalheItemPedidoRepresentation) {
        return new ItemPedido(detalheItemPedidoRepresentation.codigoProduto(), detalheItemPedidoRepresentation.nome(),
                detalheItemPedidoRepresentation.valorUnitario(), detalheItemPedidoRepresentation.quantidade(), detalheItemPedidoRepresentation.total());
    }
}
