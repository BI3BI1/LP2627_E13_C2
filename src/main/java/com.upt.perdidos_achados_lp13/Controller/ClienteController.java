package com.upt.perdidos_achados_lp13.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.upt.perdidos_achados_lp13.Entity.Cliente;
import com.upt.perdidos_achados_lp13.Entity.Registo;
import com.upt.perdidos_achados_lp13.Service.ClienteService;
import com.upt.perdidos_achados_lp13.Service.RegistoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Clientes")
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final RegistoService registoService;

    public ClienteController(ClienteService clienteService, RegistoService registoService) {
        this.clienteService = clienteService;
        this.registoService = registoService;
    }

    // Corpos dos pedidos (JSON)
    public record ClienteBody(String nome, Integer telefone, String email, String password) {}

    public record EmailBody(String email) {}

    @Operation(summary = "Criar cliente (201; 400 dados inválidos; 409 email já registado)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente criar(@RequestBody ClienteBody body) {
        return clienteService.registarCliente(body.nome(), body.telefone(), body.email(), body.password());
    }

    @Operation(summary = "Listar clientes")
    @GetMapping
    public List<Cliente> listar() {
        return clienteService.listarClientes();
    }

    @Operation(summary = "Obter cliente por id (404 se não existir)")
    @GetMapping("/{id}")
    public Cliente obter(@PathVariable Long id) {
        return clienteService.pesquisarCliente(id);
    }

    @Operation(summary = "Atualizar o email do cliente (400 email inválido; 404; 409 email já registado)")
    @PutMapping("/{id}")
    public Cliente atualizarEmail(@PathVariable Long id, @RequestBody EmailBody body) {
        return clienteService.atualizarEmail(id, body.email());
    }

    @Operation(summary = "Listar os registos de acesso do cliente (404 se o cliente não existir)")
    @GetMapping("/{id}/registos")
    public List<Registo> registos(@PathVariable Long id) {
        return registoService.listarRegistosDoCliente(id);
    }
}
