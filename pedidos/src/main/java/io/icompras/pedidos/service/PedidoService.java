package io.icompras.pedidos.service;

import io.icompras.pedidos.client.ClientesClient;
import io.icompras.pedidos.client.ProdutosClient;
import io.icompras.pedidos.client.ServicoBancarioClient;
import io.icompras.pedidos.enums.StatusPedido;
import io.icompras.pedidos.model.DadosPagamento;
import io.icompras.pedidos.model.ItemPedido;
import io.icompras.pedidos.model.Pedido;
import io.icompras.pedidos.model.enums.TipoPagamento;
import io.icompras.pedidos.model.exception.ItemNaoEncontradoException;
import io.icompras.pedidos.publisher.PagamentoPublisher;
import io.icompras.pedidos.repository.ItemPedidoRepository;
import io.icompras.pedidos.repository.PedidoRepository;
import io.icompras.pedidos.validator.PedidoValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoValidator pedidoValidator;
    private final ServicoBancarioClient servicoBancarioClient;
    private final ClientesClient clientesClient;
    private final ProdutosClient produtosClient;
    private final PagamentoPublisher pagamentoPublisher;

    @Transactional
    public Pedido criarPedido(Pedido pedido) {
        pedidoValidator.validar(pedido);
        realizarPersistencia(pedido);
        enviarSolicitacaoPagamento(pedido);

        return pedido;
    }

    private void realizarPersistencia(Pedido pedido) {
        pedidoRepository.save(pedido);
        itemPedidoRepository.saveAll(pedido.getItens());
    }

    private void enviarSolicitacaoPagamento(Pedido pedido) {
        var chavePagamento = servicoBancarioClient.solicitarPagamento(pedido);
        pedido.setChavePagamento(chavePagamento);
    }

    public void atualizarStatusPagamento(Long codigoPedido, String chavePagamento, boolean sucesso, String observacoes) {
       var pedidoEncontrado = pedidoRepository.findByCodigoAndChavePagamento(codigoPedido,chavePagamento);

       if (pedidoEncontrado.isEmpty()) {
           var msg = String.format("Pedido não encontrado para o código %d e chave de pagamento %s", codigoPedido, chavePagamento);

           log.error(msg);
           return;
       }

       Pedido pedido = pedidoEncontrado.get();

       if(sucesso) {
           prepararEPublicarPedidoPago(pedido);
       } else {
           pedido.setStatusPedido(StatusPedido.ERRO_PAGAMENTO);
           pedido.setObservacoes(observacoes);
       }

       pedidoRepository.save(pedido);
    }

    private void prepararEPublicarPedidoPago(Pedido pedido) {
        pedido.setStatusPedido(StatusPedido.PAGO);

        carregarDadosCliente(pedido);
        carregarItensPedido(pedido);

        pagamentoPublisher.publicar(pedido);
    }

    @Transactional
    public void adicionarNovoPagamento(Long codigoPedido, String dadosCartao, TipoPagamento tipoPagamento) {
        var pedidoEncontrado = pedidoRepository.findById(codigoPedido);

        if (pedidoEncontrado.isEmpty()) {
            throw new ItemNaoEncontradoException("Pedido não encontrado para o código informado.");
        }

        var pedido = pedidoEncontrado.get();

        DadosPagamento dadosPagamento = new DadosPagamento();
        dadosPagamento.setTipoPagamento(tipoPagamento);
        dadosPagamento.setDados(dadosCartao);

        pedido.setDadosPagamento(dadosPagamento);
        pedido.setStatusPedido(StatusPedido.REALIZADO);
        pedido.setObservacoes("Novo pagamento realizado, aguardando o processamento.");

        String novaChavePagamento = servicoBancarioClient.solicitarPagamento(pedido);
        pedido.setChavePagamento(novaChavePagamento);

        pedidoRepository.save(pedido);
    }

    public Optional<Pedido> carregarDadosCompletosPedido(Long codigo) {
        Optional<Pedido> pedido = pedidoRepository.findById(codigo);

        pedido.ifPresent(this::carregarDadosCliente);
        pedido.ifPresent(this::carregarItensPedido);

        return pedido;
    }

    private void carregarDadosCliente(Pedido pedido) {
        Long codigoCliente = pedido.getCodigoCliente();

        var response = clientesClient.obterDados(codigoCliente);

        pedido.setDadosCliente(response.getBody());
    }

    private void carregarItensPedido(Pedido pedido) {
        List<ItemPedido> itens = itemPedidoRepository.findByPedido(pedido);

        pedido.setItens(itens);
        pedido.getItens().forEach(this::carregarDadosProduto);
    }

    private void carregarDadosProduto(ItemPedido itemPedido) {
        Long codigoProduto = itemPedido.getCodigoProduto();

        var response = produtosClient.obterDados(codigoProduto);

        itemPedido.setNome(response.getBody().nome());
    }
}
