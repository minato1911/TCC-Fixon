package com.fixon.projeto.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    public Page<Chamado> listarTodos(Pageable pageable) {
        return chamados.findAll(pageable);
    }

    public List<Chamado> listarDisponiveis() {
        return chamados.findByStatus(StatusChamado.ABERTO);
    }

    public List<Chamado> listarPorTecnico(Long tecnicoId) {
        return chamados.findByTecnicoId(tecnicoId);
    }

    public Chamado buscar(Long id) {
        return chamados.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Chamado nao encontrado."));
    }

    @Transactional
    public Chamado criar(ChamadoRequest request) {
        validarCriacao(request);
        Operador operador = operadores.findById(request.operadorId())
                .orElseThrow(() -> new IllegalArgumentException("Operador n\u00e3o encontrado."));

        if (!operador.getAtivo()) {
            throw new IllegalArgumentException("Operador inativo n\u00e3o pode criar chamados.");
        }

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
        if (tecnicoId == null) {
            throw new IllegalArgumentException("Tecnico e obrigatorio.");
        }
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
        exigirStatus(chamado, StatusChamado.ASSUMIDO, "Chamado precisa estar assumido para iniciar deslocamento.");
        chamado.setStatus(StatusChamado.DESLOCAMENTO);
        chamado.setDataInicioDeslocamento(LocalDateTime.now());
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado chegarLocal(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        exigirStatus(chamado, StatusChamado.DESLOCAMENTO,
                "Chamado precisa estar em deslocamento para registrar chegada.");
        LocalDateTime agora = LocalDateTime.now();
        chamado.setStatus(StatusChamado.NO_LOCAL);
        chamado.setDataChegadaLocal(agora);
        if (chamado.getDataInicioDeslocamento() != null) {
            chamado.setTempoDeslocamento(
                    (int) Duration.between(chamado.getDataInicioDeslocamento(), agora).toSeconds());
        }
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado iniciarAtendimento(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        exigirStatus(chamado, StatusChamado.NO_LOCAL, "Chamado precisa estar no local para iniciar atendimento.");
        chamado.setStatus(StatusChamado.ATENDIMENTO);
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado finalizar(Long chamadoId) {
        Chamado chamado = buscar(chamadoId);
        if (chamado.getStatus() != StatusChamado.ATENDIMENTO && chamado.getStatus() != StatusChamado.NO_LOCAL) {
            throw new IllegalStateException("Chamado precisa estar em atendimento para finalizar.");
        }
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
        if (request == null || isBlank(request.observacao())) {
            throw new IllegalArgumentException("Observacao e obrigatoria.");
        }
        Chamado chamado = buscar(chamadoId);
        Tecnico tecnico = request.tecnicoId() == null
                ? null
                : tecnicos.findById(request.tecnicoId())
                        .orElseThrow(() -> new IllegalArgumentException("Tecnico nao encontrado."));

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
        return "CH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void validarCriacao(ChamadoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do chamado sao obrigatorios.");
        }
        if (request.operadorId() == null) {
            throw new IllegalArgumentException("Operador e obrigatorio.");
        }
        if (isBlank(request.categoria())) {
            throw new IllegalArgumentException("Categoria e obrigatoria.");
        }
        if (request.prioridade() == null) {
            throw new IllegalArgumentException("Prioridade e obrigatoria.");
        }
        if (isBlank(request.descricao())) {
            throw new IllegalArgumentException("Descricao e obrigatoria.");
        }
    }

    private void exigirStatus(Chamado chamado, StatusChamado esperado, String mensagem) {
        if (chamado.getStatus() != esperado) {
            throw new IllegalStateException(mensagem);
        }
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
