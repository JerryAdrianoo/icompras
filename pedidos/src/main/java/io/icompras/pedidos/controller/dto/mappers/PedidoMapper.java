package io.icompras.pedidos.controller.dto.mappers;

import io.icompras.pedidos.controller.dto.ItemPedidoDTO;
import io.icompras.pedidos.controller.dto.NovoPedidoDTO;
import io.icompras.pedidos.enums.StatusPedido;
import io.icompras.pedidos.model.ItemPedido;
import io.icompras.pedidos.model.Pedido;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PedidoMapper {
    ItemPedidoMapper ITEM_PEDIDO_MAPPER = Mappers.getMapper(ItemPedidoMapper.class);

    @Mapping(source = "itens", target = "itens", qualifiedByName = "mapItens")
    @Mapping(source = "dadosPagamento", target = "dadosPagamento")
    Pedido map(NovoPedidoDTO novoPedidoDTO);

    @Named("mapItens")
    default List<ItemPedido> mapItens(List<ItemPedidoDTO> itemPedidoDTOS) {
        return itemPedidoDTOS.stream().map(
                ITEM_PEDIDO_MAPPER::map
        ).toList();
    }

    @AfterMapping
    default void afterMapping(@MappingTarget Pedido pedido) {
        pedido.setStatusPedido(StatusPedido.REALIZADO);
        pedido.setDataPedido(LocalDateTime.now());

        var total = pedido.getItens().stream().map( item ->  item.getValorUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()) )
        ).reduce(BigDecimal.ZERO, BigDecimal::add).abs();

        pedido.setTotal(total);
        pedido.getItens().forEach(item -> item.setPedido(pedido));
    }
}