package com.fixon.projeto.model;

import java.time.LocalDateTime;

import com.fixon.projeto.Enums.PrioridadeChamado;
import com.fixon.projeto.Enums.StatusChamado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
@Entity
@Table(name = "chamados")
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String protocolo;

    @ManyToOne
    @JoinColumn(name = "operador_id")
    private Operador operador;

    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;

    private String setor;

    private String maquina;

    private String categoria;

    @Enumerated(EnumType.STRING)
    private PrioridadeChamado prioridade;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    private String imagem;

    @Enumerated(EnumType.STRING)
    private StatusChamado status;

    private Integer tempoDeslocamento = 0;

    private Integer tempoAtendimento = 0;

    private Integer tempoExcedido = 0;

    private Integer slaMinutos = 30;

    private LocalDateTime dataAbertura;

    private LocalDateTime dataAceitacao;

    private LocalDateTime dataInicioDeslocamento;

    private LocalDateTime dataChegadaLocal;

    private LocalDateTime dataEncerramento;

    public Chamado() {
    }

    public Chamado(Long id, String protocolo, Operador operador, Tecnico tecnico, String setor, String maquina,
            String categoria, PrioridadeChamado prioridade, String descricao, String imagem, StatusChamado status,
            Integer tempoDeslocamento, Integer tempoAtendimento, Integer tempoExcedido, Integer slaMinutos,
            LocalDateTime dataAbertura, LocalDateTime dataAceitacao, LocalDateTime dataInicioDeslocamento,
            LocalDateTime dataChegadaLocal, LocalDateTime dataEncerramento) {
        this.id = id;
        this.protocolo = protocolo;
        this.operador = operador;
        this.tecnico = tecnico;
        this.setor = setor;
        this.maquina = maquina;
        this.categoria = categoria;
        this.prioridade = prioridade;
        this.descricao = descricao;
        this.imagem = imagem;
        this.status = status;
        this.tempoDeslocamento = tempoDeslocamento;
        this.tempoAtendimento = tempoAtendimento;
        this.tempoExcedido = tempoExcedido;
        this.slaMinutos = slaMinutos;
        this.dataAbertura = dataAbertura;
        this.dataAceitacao = dataAceitacao;
        this.dataInicioDeslocamento = dataInicioDeslocamento;
        this.dataChegadaLocal = dataChegadaLocal;
        this.dataEncerramento = dataEncerramento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
    }

    public Operador getOperador() {
        return operador;
    }

    public void setOperador(Operador operador) {
        this.operador = operador;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public String getMaquina() {
        return maquina;
    }

    public void setMaquina(String maquina) {
        this.maquina = maquina;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public PrioridadeChamado getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(PrioridadeChamado prioridade) {
        this.prioridade = prioridade;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    public StatusChamado getStatus() {
        return status;
    }

    public void setStatus(StatusChamado status) {
        this.status = status;
    }

    public Integer getTempoDeslocamento() {
        return tempoDeslocamento;
    }

    public void setTempoDeslocamento(Integer tempoDeslocamento) {
        this.tempoDeslocamento = tempoDeslocamento;
    }

    public Integer getTempoAtendimento() {
        return tempoAtendimento;
    }

    public void setTempoAtendimento(Integer tempoAtendimento) {
        this.tempoAtendimento = tempoAtendimento;
    }

    public Integer getTempoExcedido() {
        return tempoExcedido;
    }

    public void setTempoExcedido(Integer tempoExcedido) {
        this.tempoExcedido = tempoExcedido;
    }

    public Integer getSlaMinutos() {
        return slaMinutos;
    }

    public void setSlaMinutos(Integer slaMinutos) {
        this.slaMinutos = slaMinutos;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public LocalDateTime getDataAceitacao() {
        return dataAceitacao;
    }

    public void setDataAceitacao(LocalDateTime dataAceitacao) {
        this.dataAceitacao = dataAceitacao;
    }

    public LocalDateTime getDataInicioDeslocamento() {
        return dataInicioDeslocamento;
    }

    public void setDataInicioDeslocamento(LocalDateTime dataInicioDeslocamento) {
        this.dataInicioDeslocamento = dataInicioDeslocamento;
    }

    public LocalDateTime getDataChegadaLocal() {
        return dataChegadaLocal;
    }

    public void setDataChegadaLocal(LocalDateTime dataChegadaLocal) {
        this.dataChegadaLocal = dataChegadaLocal;
    }

    public LocalDateTime getDataEncerramento() {
        return dataEncerramento;
    }

    public void setDataEncerramento(LocalDateTime dataEncerramento) {
        this.dataEncerramento = dataEncerramento;
    }
}
