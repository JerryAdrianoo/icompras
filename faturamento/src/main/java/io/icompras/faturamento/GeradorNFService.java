package io.icompras.faturamento;

import io.icompras.faturamento.model.Pedido;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GeradorNFService {

    public void gerar(Pedido pedido) {
        log.info("Gerada a nota fiscal para o pedido {} ", pedido.codigo());
    }
}
