package com.upt.perdidos_achados_lp13.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.perdidos_achados_lp13.Entity.Espaco;
import com.upt.perdidos_achados_lp13.Repository.EspacoRepository;

@Service
public class EspacoService {

    private final EspacoRepository espacoRepository;

    public EspacoService(EspacoRepository espacoRepository) {
        this.espacoRepository = espacoRepository;
    }

    // Listar espaços
    public List<Espaco> listarEspacos() {
        return espacoRepository.findAll();
    }

    // Pesquisar espaço pelo ID
    public Espaco pesquisarEspaco(Long id) {
        return espacoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espaço não encontrado!"));
    }

    // Registar espaço
    public Espaco registarEspaco(String sala) {

        if (sala == null || sala.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome da sala é obrigatório!");
        }

        for (Espaco e : espacoRepository.findAll()) {
            if (e.getSala().equals(sala.trim())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este espaço já está registado!");
            }
        }

        Espaco espaco = new Espaco(sala.trim());
        return espacoRepository.save(espaco);
    }
}
