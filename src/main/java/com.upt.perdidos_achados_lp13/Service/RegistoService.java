package com.upt.perdidos_achados_lp13.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.upt.perdidos_achados_lp13.Entity.Cliente;
import com.upt.perdidos_achados_lp13.Entity.Espaco;
import com.upt.perdidos_achados_lp13.Entity.Registo;
import com.upt.perdidos_achados_lp13.Repository.ClienteRepository;
import com.upt.perdidos_achados_lp13.Repository.EspacoRepository;
import com.upt.perdidos_achados_lp13.Repository.RegistoRepository;

@Service
public class RegistoService {

    private final RegistoRepository registoRepository;
    private final ClienteRepository clienteRepository;
    private final EspacoRepository espacoRepository;

    public RegistoService(
            RegistoRepository registoRepository,
            ClienteRepository clienteRepository,
            EspacoRepository espacoRepository) {

        this.registoRepository = registoRepository;
        this.clienteRepository = clienteRepository;
        this.espacoRepository = espacoRepository;
    }

    // Listar todos os registos
    public List<Registo> listarRegistos() {
        return registoRepository.findAll();
    }

    // Listar registos de um cliente
    @Transactional(readOnly = true)
    public List<Registo> listarRegistosDoCliente(Long idCliente) {

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        return new ArrayList<>(cliente.getRegistos());
    }

    // Registar entrada ou saída
    public Registo registarAcesso(Long idCliente, Long idEspaco, String tipo) {

        if (idCliente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O clienteId é obrigatório!");
        }

        if (idEspaco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O espacoId é obrigatório!");
        }

        if (tipo == null || (!tipo.equals("ENTRADA") && !tipo.equals("SAIDA"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido! Utilizar ENTRADA ou SAIDA.");
        }

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        Espaco espaco = espacoRepository.findById(idEspaco)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espaço não encontrado!"));

        Registo registo = new Registo(cliente, espaco, tipo);
        return registoRepository.save(registo);
    }
}
