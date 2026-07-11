package io.icompras.pedidos.controller;

import io.icompras.pedidos.controller.dto.AdicaoNovoPagamentoDTO;
import io.icompras.pedidos.controller.dto.NovoPedidoDTO;
import io.icompras.pedidos.controller.dto.mappers.PedidoMapper;
import io.icompras.pedidos.model.ErroResposta;
import io.icompras.pedidos.model.exception.ItemNaoEncontradoException;
import io.icompras.pedidos.model.exception.ValidationException;
import io.icompras.pedidos.publisher.mapper.DetalhePedidoMapper;
import io.icompras.pedidos.publisher.representation.DetalhePedidoRepresentation;
import io.icompras.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoMapper pedidoMapper;
    private final DetalhePedidoMapper detalhePedidoMapper;

    @PostMapping
    public ResponseEntity<Object> criar(@RequestBody NovoPedidoDTO dto) {
        try {
            var pedido = pedidoMapper.map(dto);
            var novoPedido = pedidoService.criarPedido(pedido);

            return ResponseEntity.ok(novoPedido.getCodigo());
        } catch (ValidationException validationException) {
            var erro = new ErroResposta("Erro validação", validationException.getField(), validationException.getMessage());
            return ResponseEntity.badRequest().body(erro);
        }
    }

    @PostMapping("pagamentos")
    public ResponseEntity<Object> adicionarNovoPagamento(@RequestBody AdicaoNovoPagamentoDTO adicaoNovoPagamentoDTO) {
        try {
        pedidoService.adicionarNovoPagamento(adicaoNovoPagamentoDTO.codigoPedido(), adicaoNovoPagamentoDTO.dados(),adicaoNovoPagamentoDTO.tipoPagamento());
        return ResponseEntity.noContent().build();
        } catch (ItemNaoEncontradoException itemNaoEncontradoException) {
            var erro = new ErroResposta("Item não encontrado", "codigoPedido", itemNaoEncontradoException.getMessage());
            return ResponseEntity.badRequest().body(erro);
        }
    }

    @GetMapping("{codigo}")
    public ResponseEntity<DetalhePedidoRepresentation> obterDetalhesPedido(@PathVariable Long codigo) {
        return pedidoService.carregarDadosCompletosPedido(codigo)
                .map(detalhePedidoMapper::map)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
