package io.icompras.faturamento.subscriber;

import io.icompras.faturamento.service.GeradorNotaFiscalService;
import io.icompras.faturamento.mapper.PedidoMapper;
import io.icompras.faturamento.model.Pedido;
import io.icompras.faturamento.subscriber.representation.DetalhePedidoRepresentation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoPagoSubscriber {

    private final ObjectMapper mapper;
    private final GeradorNotaFiscalService geradorNotaFiscalService;
    private final PedidoMapper pedidoMapper;

    @KafkaListener(groupId = "icompras-faturamento", topics = "${icompras.config.kafka.topics.pedidos-pagos}")
    public void listen(String json) {
        try {
            log.info("Recebendo pedido para faturamento: {}", json);

            var representation = mapper.readValue(json, DetalhePedidoRepresentation.class);

            Pedido pedido = pedidoMapper.map(representation);

            geradorNotaFiscalService.gerar(pedido);
        } catch (RuntimeException e) {
            log.error("Erro na consumação do topico de pedidos pagos", e);
            throw e;
        }
    }
}
