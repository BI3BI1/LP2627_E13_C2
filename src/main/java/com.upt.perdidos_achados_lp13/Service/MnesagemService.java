package com.upt.perdidos_achados_lp13.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.perdidos_achados_lp13.Entity.Cliente;
import com.upt.perdidos_achados_lp13.Entity.Funcionario;
import com.upt.perdidos_achados_lp13.Entity.Mensagem;
import com.upt.perdidos_achados_lp13.Entity.Objeto;
import com.upt.perdidos_achados_lp13.Repository.ClienteRepository;
import com.upt.perdidos_achados_lp13.Repository.FuncionarioRepository;
import com.upt.perdidos_achados_lp13.Repository.MensagemRepository;
import com.upt.perdidos_achados_lp13.Repository.ObjetoRepository;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final ClienteRepository clienteRepository;
    private final ObjetoRepository objetoRepository;
    private final FuncionarioRepository funcionarioRepository;

    public MensagemService(
            MensagemRepository mensagemRepository,
            ClienteRepository clienteRepository,
            ObjetoRepository objetoRepository,
            FuncionarioRepository funcionarioRepository) {

        this.mensagemRepository = mensagemRepository;
        this.clienteRepository = clienteRepository;
        this.objetoRepository = objetoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    // Listar todas as mensagens
    public List<Mensagem> listarMensagens() {
        return mensagemRepository.findAll();
    }

    // Consultar mensagens de um objeto
    public List<Mensagem> verMensagensDoObjeto(Long idObjeto) {

        objetoRepository.findById(idObjeto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto não encontrado!"));

        List<Mensagem> resultado = new ArrayList<>();

        for (Mensagem m : mensagemRepository.findAll()) {
            if (m.getObjeto().getId().equals(idObjeto)) {
                resultado.add(m);
            }
        }

        return resultado;
    }

    // Cliente contacta Perdidos e Achados
    public Mensagem contactarPerdidosEAchados(Long idCliente, Long idObjeto, String canal, String texto) {

        if (idCliente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O clienteId é obrigatório!");
        }

        if (texto == null || texto.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O texto da mensagem é obrigatório!");
        }

        if (texto.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A mensagem não pode ultrapassar 1000 caracteres!");
        }

        if (canal == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Canal inválido! Utilizar FORUM, TELEFONE ou EMAIL.");
        }

        String canalMaiusculas = canal.trim().toUpperCase();

        if (!canalMaiusculas.equals("FORUM") && !canalMaiusculas.equals("TELEFONE")
                && !canalMaiusculas.equals("EMAIL")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Canal inválido! Utilizar FORUM, TELEFONE ou EMAIL.");
        }

        Objeto objeto = objetoRepository.findById(idObjeto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto não encontrado!"));

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        Mensagem mensagem = new Mensagem(cliente, objeto, texto.trim(), canalMaiusculas);
        return mensagemRepository.save(mensagem);
    }

    // Funcionário responde a uma mensagem
    public Mensagem responderCliente(Long idMensagem, Long idFuncionario, String resposta) {

        if (idFuncionario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O funcionarioId é obrigatório!");
        }

        if (resposta == null || resposta.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A resposta é obrigatória!");
        }

        if (resposta.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A resposta não pode ultrapassar 1000 caracteres!");
        }

        Mensagem mensagem = mensagemRepository.findById(idMensagem)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mensagem não encontrada!"));

        Funcionario funcionario = funcionarioRepository.findById(idFuncionario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado!"));

        mensagem.responder(funcionario, resposta.trim());
        return mensagemRepository.save(mensagem);
    }
}
