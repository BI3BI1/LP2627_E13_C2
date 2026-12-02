package com.upt.perdidos_achados_lp13.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.perdidos_achados_lp13.Entity.Cliente;
import com.upt.perdidos_achados_lp13.Repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Listar clientes
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    // Pesquisar cliente pelo ID
    public Cliente pesquisarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));
    }

    // Registar cliente
    public Cliente registarCliente(String nome, Integer telefone, String email, String password) {

        if (nome == null || nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome é obrigatório!");
        }

        if (telefone == null || telefone < 100000000 || telefone > 999999999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O número de telefone deve ter 9 dígitos!");
        }

        if (email == null || !email.contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email inválido!");
        }

        if (password == null || password.length() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A password deve ter pelo menos 4 caracteres!");
        }

        for (Cliente c : clienteRepository.findAll()) {
            if (c.getEmail().equals(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este email já está registado!");
            }
        }

        Cliente cliente = new Cliente(nome.trim(), telefone, email, password);
        return clienteRepository.save(cliente);
    }

    // Atualizar email
    public Cliente atualizarEmail(Long id, String novoEmail) {

        Cliente cliente = pesquisarCliente(id);

        if (novoEmail == null || !novoEmail.contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email inválido!");
        }

        for (Cliente c : clienteRepository.findAll()) {
            if (c.getEmail().equals(novoEmail) && !c.getIdC().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este email já está registado!");
            }
        }

        cliente.setEmail(novoEmail);
        return clienteRepository.save(cliente);
    }
}
