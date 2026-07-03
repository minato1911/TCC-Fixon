package com.fixon.projeto.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fixon.projeto.dto.ChamadoRequest;
import com.fixon.projeto.dto.ObservacaoRequest;
import com.fixon.projeto.model.Chamado;
import com.fixon.projeto.model.Observacao;
import com.fixon.projeto.service.ChamadoService;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping
    public List<Chamado> listar() {
        return chamadoService.listarTodos();
    }

    @GetMapping("/disponiveis")
    public List<Chamado> disponiveis() {
        return chamadoService.listarDisponiveis();
    }

    @GetMapping("/{id}")
    public Chamado buscar(@PathVariable Long id) {
        return chamadoService.buscar(id);
    }

    @PostMapping
    public Chamado criar(@RequestBody ChamadoRequest request) {
        return chamadoService.criar(request);
    }

    @PostMapping("/{id}/assumir")
    public Chamado assumir(@PathVariable Long id, @RequestParam Long tecnicoId) {
        return chamadoService.assumir(id, tecnicoId);
    }

    @PostMapping("/{id}/deslocamento")
    public Chamado iniciarDeslocamento(@PathVariable Long id) {
        return chamadoService.iniciarDeslocamento(id);
    }

    @PostMapping("/{id}/chegada")
    public Chamado chegarLocal(@PathVariable Long id) {
        return chamadoService.chegarLocal(id);
    }

    @PostMapping("/{id}/atendimento")
    public Chamado iniciarAtendimento(@PathVariable Long id) {
        return chamadoService.iniciarAtendimento(id);
    }

    @PostMapping("/{id}/finalizar")
    public Chamado finalizar(@PathVariable Long id) {
        return chamadoService.finalizar(id);
    }

    @GetMapping("/{id}/observacoes")
    public List<Observacao> observacoes(@PathVariable Long id) {
        return chamadoService.listarObservacoes(id);
    }

    @PostMapping("/{id}/observacoes")
    public Observacao adicionarObservacao(@PathVariable Long id, @RequestBody ObservacaoRequest request) {
        return chamadoService.adicionarObservacao(id, request);
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    public ResponseEntity<String> erroValidacao(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
