package com.fixon.projeto.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixon.projeto.Enums.StatusChamado;
import com.fixon.projeto.Enums.TipoObservacao;
import com.fixon.projeto.dto.ChamadoRequest;
import com.fixon.projeto.dto.ObservacaoRequest;
import com.fixon.projeto.model.Chamado;
import com.fixon.projeto.model.Observacao;
import com.fixon.projeto.model.Operador;
import com.fixon.projeto.model.Tecnico;
import com.fixon.projeto.repository.ChamadoRepository;
import com.fixon.projeto.repository.ObservacaoRepository;
import com.fixon.projeto.repository.OperadorRepository;
import com.fixon.projeto.repository.TecnicoRepository;

@Service
public class ChamadoService {

    private static final List<StatusChamado> STATUS_ATIVOS = List.of(
            StatusChamado.ASSUMIDO,
            StatusChamado.DESLOCAMENTO,
            StatusChamado.NO_LOCAL,
            StatusChamado.ATENDIMENTO);

    private final ChamadoRepository chamados;
    private final OperadorRepository operadores;
    private final TecnicoRepository tecnicos;
    private final ObservacaoRepository observacoes;

    public ChamadoService(
            ChamadoRepository chamados,
            OperadorRepository operadores,
            TecnicoRepository tecnicos,
            ObservacaoRepository observacoes) {
        this.chamados = chamados;
        this.operadores = operadores;
        this.tecnicos = tecnicos;
        this.observacoes = observacoes;
    }

    public List<Chamado> listarTodos() {
        return chamados.findAll();
    }

    public List<Chamado> listarDisponiveis() {
        return chamados.findByStatus(StatusChamado.ABERTO);
    }

    public Chamado buscar(Long id) {
        return chamados.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Chamado nao encontrado."));
    }

    @Transactional
    public Chamado criar(ChamadoRequest request) {
        Operador operador = operadores.findById(request.operadorId())
                .orElseThrow(() -> new IllegalArgumentException("Operador nao encontrado."));

        Chamado chamado = new Chamado();
        chamado.setOperador(operador);
        chamado.setProtocolo(gerarProtocolo());
        chamado.setSetor(request.setor());
        chamado.setMaquina(request.maquina());
        chamado.setCategoria(request.categoria());
        chamado.setPrioridade(request.prioridade());
        chamado.setDescricao(request.descricao());
        chamado.setImagem(request.imagem());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());

        return chamados.save(chamado);
    }

    @Transactional
    public Chamado assumir(Long chamadoId, Long tecnicoId) {
        if (chamados.existsByTecnicoIdAndStatusIn(tecnicoId, STATUS_ATIVOS)) {
            throw new IllegalStateException("Tecnico ja possui chamado ativo.");
        }

        Chamado chamado = buscar(chamadoId);
        Tecnico tecnico = tecnicos.findById(tecnicoId)
                .orElseThrow(() -> new IllegalArgumentException("Tecnico nao encontrado."));

        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new IllegalStateException("Chamado nao esta disponivel para assumir.");
        }

        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.ASSUMIDO);
        chamado.setDataAceitacao(LocalDateTime.now());
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado iniciarDeslocamento(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        chamado.setStatus(StatusChamado.DESLOCAMENTO);
        chamado.setDataInicioDeslocamento(LocalDateTime.now());
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado chegarLocal(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        LocalDateTime agora = LocalDateTime.now();
        chamado.setStatus(StatusChamado.NO_LOCAL);
        chamado.setDataChegadaLocal(agora);
        if (chamado.getDataInicioDeslocamento() != null) {
            chamado.setTempoDeslocamento((int) Duration.between(chamado.getDataInicioDeslocamento(), agora).toSeconds());
        }
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado iniciarAtendimento(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        chamado.setStatus(StatusChamado.ATENDIMENTO);
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado finalizar(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        LocalDateTime agora = LocalDateTime.now();
        chamado.setStatus(StatusChamado.FINALIZADO);
        chamado.setDataEncerramento(agora);
        if (chamado.getDataChegadaLocal() != null) {
            int atendimento = (int) Duration.between(chamado.getDataChegadaLocal(), agora).toSeconds();
            chamado.setTempoAtendimento(atendimento);
            chamado.setTempoExcedido(Math.max(0, atendimento - chamado.getSlaMinutos() * 60));
        }
        return chamados.save(chamado);
    }

    @Transactional
    public Observacao adicionarObservacao(Long chamadoId, ObservacaoRequest request) {
        Chamado chamado = buscar(chamadoId);
        Tecnico tecnico = request.tecnicoId() == null
                ? null
                : tecnicos.findById(request.tecnicoId()).orElseThrow(() -> new IllegalArgumentException("Tecnico nao encontrado."));

        Observacao observacao = new Observacao();
        observacao.setChamado(chamado);
        observacao.setTecnico(tecnico);
        observacao.setTipo(request.tipo() == null ? TipoObservacao.OBSERVACAO : request.tipo());
        observacao.setObservacao(request.observacao());
        return observacoes.save(observacao);
    }

    public List<Observacao> listarObservacoes(Long chamadoId) {
        return observacoes.findByChamadoIdOrderByDataDesc(chamadoId);
    }

    private String gerarProtocolo() {
        return "CH-" + System.currentTimeMillis();
    }
}
