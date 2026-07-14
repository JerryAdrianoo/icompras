package io.icompras.clientes.controller;

import io.icompras.clientes.model.Cliente;
import io.icompras.clientes.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<Cliente> salvar(@RequestBody Cliente cliente){
         clienteService.salvar(cliente);
         return ResponseEntity.ok(cliente);
    }

    @GetMapping("{codigo}") //@PathVariable vai pegar o id da URL e passar no parametro do método
    public ResponseEntity<Cliente> obterDados(@PathVariable("codigo") Long codigo) {
        return clienteService.obterPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
