package io.icompras.pedidos.service;

import io.icompras.pedidos.enums.StatusPedido;
import io.icompras.pedidos.repository.PedidoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AtualizacaoStatusPedidoService {

    private final PedidoRepository pedidoRepository;

    @Transactional
    public void atualizarStatus(Long codigo, StatusPedido statusPedido, String urlNotaFiscal, String rastreio) {
        pedidoRepository.findById(codigo).ifPresent(pedido -> {
            pedido.setStatusPedido(statusPedido);
            if (urlNotaFiscal != null) {
                pedido.setUrlNotaFiscal(urlNotaFiscal);
            }
            if (rastreio != null) {
                pedido.setCodigoRastreio(rastreio);
            }
        });
    }
}
