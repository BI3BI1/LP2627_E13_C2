package com.upt.perdidos_achados_lp13.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.perdidos_achados_lp13.Entity.Funcionario;
import com.upt.perdidos_achados_lp13.Repository.FuncionarioRepository;

@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    // Listar funcionários
    public List<Funcionario> listarFuncionarios() {
        return funcionarioRepository.findAll();
    }

    // Pesquisar funcionário pelo ID
    public Funcionario pesquisarFuncionario(Long id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado!"));
    }

    // Registar funcionário
    public Funcionario registarFuncionario(String nome, String email, String password) {

        if (nome == null || nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome é obrigatório!");
        }

        if (email == null || !email.contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email inválido!");
        }

        if (password == null || password.length() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A password deve ter pelo menos 4 caracteres!");
        }

        for (Funcionario f : funcionarioRepository.findAll()) {
            if (f.getEmail().equals(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este email já está registado!");
            }
        }

        Funcionario funcionario = new Funcionario(nome.trim(), email, password);
        return funcionarioRepository.save(funcionario);
    }
}
