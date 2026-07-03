package com.fixon.projeto.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import com.fixon.projeto.dto.ChamadoResponse;
import com.fixon.projeto.dto.ObservacaoRequest;
import com.fixon.projeto.dto.ObservacaoResponse;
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
    public Page<ChamadoResponse> listar(Pageable pageable) {
        return chamadoService.listarTodos(pageable).map(ChamadoResponse::from);
    }

    @GetMapping("/disponiveis")
    public List<ChamadoResponse> disponiveis() {
        return chamadoService.listarDisponiveis().stream().map(ChamadoResponse::from).toList();
    }

    @GetMapping("/tecnico/{tecnicoId}")
    public List<ChamadoResponse> porTecnico(@PathVariable Long tecnicoId) {
        return chamadoService.listarPorTecnico(tecnicoId).stream().map(ChamadoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscar(@PathVariable Long id) {
        return ChamadoResponse.from(chamadoService.buscar(id));
    }

    @PostMapping
    public ChamadoResponse criar(@RequestBody ChamadoRequest request) {
        return ChamadoResponse.from(chamadoService.criar(request));
    }

    @PostMapping("/{id}/assumir")
    public ChamadoResponse assumir(@PathVariable Long id, @RequestParam Long tecnicoId) {
        return ChamadoResponse.from(chamadoService.assumir(id, tecnicoId));
    }

    @PostMapping("/{id}/deslocamento")
    public ChamadoResponse iniciarDeslocamento(@PathVariable Long id) {
        return ChamadoResponse.from(chamadoService.iniciarDeslocamento(id));
    }

    @PostMapping("/{id}/chegada")
    public ChamadoResponse chegarLocal(@PathVariable Long id) {
        return ChamadoResponse.from(chamadoService.chegarLocal(id));
    }

    @PostMapping("/{id}/atendimento")
    public ChamadoResponse iniciarAtendimento(@PathVariable Long id) {
        return ChamadoResponse.from(chamadoService.iniciarAtendimento(id));
    }

    @PostMapping("/{id}/finalizar")
    public ChamadoResponse finalizar(@PathVariable Long id) {
        return ChamadoResponse.from(chamadoService.finalizar(id));
    }

    @GetMapping("/{id}/observacoes")
    public List<ObservacaoResponse> observacoes(@PathVariable Long id) {
        return chamadoService.listarObservacoes(id).stream().map(ObservacaoResponse::from).toList();
    }

    @PostMapping("/{id}/observacoes")
    public ObservacaoResponse adicionarObservacao(@PathVariable Long id, @RequestBody ObservacaoRequest request) {
        return ObservacaoResponse.from(chamadoService.adicionarObservacao(id, request));
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    public ResponseEntity<String> erroValidacao(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
