package io.icompras.pedidos.controller.dto.mappers;

import io.icompras.pedidos.controller.dto.ItemPedidoDTO;
import io.icompras.pedidos.model.ItemPedido;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ItemPedidoMapper {
    ItemPedido map(ItemPedidoDTO itemPedidoDTO);
}
