package io.icompras.faturamento.service;

import io.icompras.faturamento.model.Pedido;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotaFiscalService {

    @Value("classpath:report/nota-fiscal.jrxml")
    private Resource notaFiscal;

    @Value("classpath:report/logo-icompras.png")
    private Resource logo;

    public byte[] gerarNota(Pedido pedido) {
        try (var inputStream = notaFiscal.getInputStream()) {

            Map<String, Object> params = new HashMap<>();

            params.put("NOME", pedido.cliente().nome());
            params.put("CPF", pedido.cliente().cpf());
            params.put("LOGRADOURO", pedido.cliente().logradouro());
            params.put("BAIRRO", pedido.cliente().bairro());
            params.put("NUMERO", pedido.cliente().numero());
            params.put("EMAIL", pedido.cliente().email());
            params.put("TELEFONE", pedido.cliente().telefone());
            params.put("DATA_PEDIDO", pedido.data());
            params.put("TOTAL_PEDIDO", pedido.total());
            params.put("LOGO", logo.getFile().getAbsolutePath());

            var dataSource = new JRBeanCollectionDataSource(pedido.itens());

            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

            return JasperExportManager.exportReportToPdf(jasperPrint);

        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }
}
