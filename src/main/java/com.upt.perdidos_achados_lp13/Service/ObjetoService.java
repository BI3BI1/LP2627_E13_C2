package com.upt.perdidos_achados_lp13.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.upt.perdidos_achados_lp13.Entity.Cliente;
import com.upt.perdidos_achados_lp13.Entity.Espaco;
import com.upt.perdidos_achados_lp13.Entity.HistoricoEstado;
import com.upt.perdidos_achados_lp13.Entity.Levantamento;
import com.upt.perdidos_achados_lp13.Entity.Mensagem;
import com.upt.perdidos_achados_lp13.Entity.Objeto;
import com.upt.perdidos_achados_lp13.Entity.Registo;
import com.upt.perdidos_achados_lp13.Repository.ClienteRepository;
import com.upt.perdidos_achados_lp13.Repository.EspacoRepository;
import com.upt.perdidos_achados_lp13.Repository.LevantamentoRepository;
import com.upt.perdidos_achados_lp13.Repository.MensagemRepository;
import com.upt.perdidos_achados_lp13.Repository.ObjetoRepository;

@Service
@Transactional
public class ObjetoService {

    private final ObjetoRepository objetoRepository;
    private final ClienteRepository clienteRepository;
    private final EspacoRepository espacoRepository;
    private final LevantamentoRepository levantamentoRepository;
    private final MensagemRepository mensagemRepository;

    public ObjetoService(
            ObjetoRepository objetoRepository,
            ClienteRepository clienteRepository,
            EspacoRepository espacoRepository,
            LevantamentoRepository levantamentoRepository,
            MensagemRepository mensagemRepository) {

        this.objetoRepository = objetoRepository;
        this.clienteRepository = clienteRepository;
        this.espacoRepository = espacoRepository;
        this.levantamentoRepository = levantamentoRepository;
        this.mensagemRepository = mensagemRepository;
    }

    // Listar todos os objetos
    public List<Objeto> listarObjetos() {
        return objetoRepository.findAll();
    }

    // Pesquisar objeto pelo ID
    public Objeto pesquisarObjeto(Long id) {
        return objetoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto não encontrado!"));
    }

    // Histórico de estados de um objeto
    public List<HistoricoEstado> historicoDoObjeto(Long id) {
        Objeto objeto = pesquisarObjeto(id);
        return new ArrayList<>(objeto.getHistorico());
    }

    // Registar objeto encontrado (fica ACHADO)
    public Objeto registarObjeto(Long idEspaco, String nome, String tipo) {

        if (idEspaco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O espacoId é obrigatório!");
        }

        if (nome == null || nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do objeto é obrigatório!");
        }

        Espaco espaco = espacoRepository.findById(idEspaco)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espaço não encontrado!"));

        Objeto objeto = new Objeto(nome.trim(), tipo, "ACHADO", null, espaco);
        return objetoRepository.save(objeto);
    }

    // Reportar objeto perdido (fica PERDIDO)
    public Objeto reportarObjetoPerdido(Long idCliente, Long idEspaco, String nome, String tipo) {

        if (idEspaco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O espacoId é obrigatório!");
        }

        if (nome == null || nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do objeto é obrigatório!");
        }

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        Espaco espaco = espacoRepository.findById(idEspaco)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espaço não encontrado!"));

        Objeto objeto = new Objeto(nome.trim(), tipo, "PERDIDO", cliente, espaco);
        return objetoRepository.save(objeto);
    }

    // Alterar estado de um objeto
    public Objeto alterarEstado(Long idObjeto, String estado) {

        if (estado == null || estado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O estado é obrigatório!");
        }

        String novoEstado = estado.trim().toUpperCase();

        if (!novoEstado.equals("PERDIDO") && !novoEstado.equals("ACHADO") && !novoEstado.equals("ENTREGUE")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido! Utilizar PERDIDO, ACHADO ou ENTREGUE.");
        }

        Objeto objeto = pesquisarObjeto(idObjeto);

        objeto.mudarEstado(novoEstado);
        return objetoRepository.save(objeto);
    }

    // Cliente reclama um objeto
    public Objeto reclamarObjeto(Long idObjeto, Long idCliente) {

        if (idCliente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O clienteId é obrigatório!");
        }

        Objeto objeto = pesquisarObjeto(idObjeto);

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        // O cliente tem de ter passado o cartão no espaço do objeto
        boolean passouNoEspaco = false;

        for (Registo r : cliente.getRegistos()) {
            if (r.getEspaco().getId().equals(objeto.getEspaco().getId())) {
                passouNoEspaco = true;
            }
        }

        if (!passouNoEspaco) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O cliente não passou o cartão no espaço do objeto, por isso não pode reclamá-lo!");
        }

        if (cliente.getReclamados().contains(objeto)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O cliente já reclamou este objeto!");
        }

        cliente.getReclamados().add(objeto);
        clienteRepository.save(cliente);
        return objeto;
    }

    // Cliente levanta um objeto
    public Levantamento registarLevantamento(Long idObjeto, Long idCliente) {

        if (idCliente == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O clienteId é obrigatório!");
        }

        Objeto objeto = pesquisarObjeto(idObjeto);

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado!"));

        if (!cliente.getReclamados().contains(objeto)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O cliente tem de reclamar o objeto antes de o levantar!");
        }

        if (objeto.getEstado().equals("ENTREGUE")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O objeto já foi entregue!");
        }

        objeto.mudarEstado("ENTREGUE");
        objetoRepository.save(objeto);

        Levantamento levantamento = new Levantamento(cliente, objeto);
        return levantamentoRepository.save(levantamento);
    }

    // Eliminar objeto
    public void eliminarObjeto(Long idObjeto) {

        Objeto objeto = pesquisarObjeto(idObjeto);

        for (Levantamento l : levantamentoRepository.findAll()) {
            if (l.getObj().getId().equals(idObjeto)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Não é possível eliminar: o objeto tem levantamentos associados!");
            }
        }

        for (Mensagem m : mensagemRepository.findAll()) {
            if (m.getObjeto().getId().equals(idObjeto)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Não é possível eliminar: o objeto tem mensagens associadas!");
            }
        }

        for (Cliente c : clienteRepository.findAll()) {
            if (c.getReclamados().contains(objeto)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Não é possível eliminar: o objeto foi reclamado por um cliente!");
            }
        }

        objetoRepository.delete(objeto);
    }
}
