package com.fixon.projeto.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fixon.projeto.dto.UsuarioRequest;
import com.fixon.projeto.model.Administrador;
import com.fixon.projeto.model.Operador;
import com.fixon.projeto.model.Tecnico;
import com.fixon.projeto.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/administradores")
    public List<Administrador> administradores() {
        return usuarioService.listarAdministradores();
    }

    @GetMapping("/operadores")
    public List<Operador> operadores() {
        return usuarioService.listarOperadores();
    }

    @GetMapping("/tecnicos")
    public List<Tecnico> tecnicos() {
        return usuarioService.listarTecnicos();
    }

    @PostMapping
    public Object criar(@RequestBody UsuarioRequest request) {
        return usuarioService.criar(request);
    }
}
