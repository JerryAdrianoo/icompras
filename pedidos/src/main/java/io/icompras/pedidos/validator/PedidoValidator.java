package io.icompras.pedidos.validator;

import feign.FeignException;
import io.icompras.pedidos.client.ClientesClient;
import io.icompras.pedidos.client.ProdutosClient;
import io.icompras.pedidos.client.representation.ClienteRepresentation;
import io.icompras.pedidos.client.representation.ProdutoRepresentation;
import io.icompras.pedidos.model.ItemPedido;
import io.icompras.pedidos.model.Pedido;
import io.icompras.pedidos.model.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoValidator {

    private final ProdutosClient produtosClient;
    private final ClientesClient clientesClient;
    
    public void validar(Pedido pedido) {
        Long codigoCliente = pedido.getCodigoCliente();
        validarCliente(codigoCliente);
        pedido.getItens().forEach(this::validarItem);
    }

    private void validarCliente(Long codigoCliente) {
        try {
            var response = clientesClient.obterDados(codigoCliente);
            ClienteRepresentation clienteRepresentation = response.getBody();

            log.info("Cliente de código {} encontrado: {}", clienteRepresentation.codigo(), clienteRepresentation.nome());

            if (!clienteRepresentation.ativo()) {
                throw new ValidationException("Cliente invalido", "Cliente inativo");
            }
        } catch (FeignException.NotFound feignException) {
            var message = (String.format("Cliente de código %d não encontrado.", codigoCliente));
            throw new ValidationException("codigoCliente", message);
        }

    }

    private void validarItem(ItemPedido itemPedido) {
        try {
            var response = produtosClient.obterDados(itemPedido.getCodigoProduto());
            ProdutoRepresentation produto = response.getBody();

            log.info("Produto de código {} encontrado: {}", produto.codigo(), produto.nome());

            if (!produto.ativo()) {
                throw new ValidationException("codigoProduto", "Produto inativo");
            }
        } catch (FeignException.NotFound feignException) {
            var message = (String.format("Produto de código %d não encontrado.", itemPedido.getCodigoProduto()));
            throw new ValidationException("codigoProduto", message);
        }
    }
}
