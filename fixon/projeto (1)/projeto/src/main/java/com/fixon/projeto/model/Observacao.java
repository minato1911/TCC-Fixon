package com.fixon.projeto.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fixon.projeto.Enums.TipoObservacao;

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
@Table(name = "observacoes")
public class Observacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chamado_id")
    private Chamado chamado;

    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;

    @Enumerated(EnumType.STRING)
    private TipoObservacao tipo;

    @Column(columnDefinition = "TEXT")
    private String observacao;

    @CreationTimestamp
    private LocalDateTime data;

    public Observacao() {
    }

    public Observacao(Long id, Chamado chamado, Tecnico tecnico, TipoObservacao tipo, String observacao, LocalDateTime data) {
        this.id = id;
        this.chamado = chamado;
        this.tecnico = tecnico;
        this.tipo = tipo;
        this.observacao = observacao;
        this.data = data;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Chamado getChamado() {
        return chamado;
    }

    public void setChamado(Chamado chamado) {
        this.chamado = chamado;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public TipoObservacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoObservacao tipo) {
        this.tipo = tipo;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }
}
