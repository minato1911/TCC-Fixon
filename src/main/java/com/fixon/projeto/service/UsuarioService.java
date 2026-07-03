package com.fixon.projeto.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixon.projeto.dto.UsuarioRequest;
import com.fixon.projeto.model.Administrador;
import com.fixon.projeto.model.Operador;
import com.fixon.projeto.model.Tecnico;
import com.fixon.projeto.repository.AdministradorRepository;
import com.fixon.projeto.repository.OperadorRepository;
import com.fixon.projeto.repository.TecnicoRepository;

@Service
public class UsuarioService {

    private final AdministradorRepository administradores;
    private final OperadorRepository operadores;
    private final TecnicoRepository tecnicos;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(
            AdministradorRepository administradores,
            OperadorRepository operadores,
            TecnicoRepository tecnicos) {
        this.administradores = administradores;
        this.operadores = operadores;
        this.tecnicos = tecnicos;
    }

    public List<Administrador> listarAdministradores() {
        return administradores.findAll();
    }

    public List<Operador> listarOperadores() {
        return operadores.findAll();
    }

    public List<Tecnico> listarTecnicos() {
        return tecnicos.findAll();
    }

    @Transactional
    public Object criar(UsuarioRequest request) {
        validar(request);
        String perfil = request.perfil() == null ? "OPERADOR" : request.perfil().toUpperCase(Locale.ROOT);
        return switch (perfil) {
            case "ADMIN", "ADMINISTRADOR" -> criarAdministrador(request);
            case "TECNICO", "TÉCNICO" -> criarTecnico(request);
            default -> criarOperador(request);
        };
    }

    private Administrador criarAdministrador(UsuarioRequest request) {
        Administrador admin = new Administrador();
        admin.setNome(request.nome());
        admin.setEmail(normalize(request.email()));
        admin.setSenha(encoder.encode(request.senha()));
        return administradores.save(admin);
    }

    private Operador criarOperador(UsuarioRequest request) {
        Operador operador = new Operador();
        operador.setNome(request.nome());
        operador.setEmail(normalize(request.email()));
        operador.setSenha(encoder.encode(request.senha()));
        operador.setTelefone(request.telefone());
        return operadores.save(operador);
    }

    private Tecnico criarTecnico(UsuarioRequest request) {
        Tecnico tecnico = new Tecnico();
        tecnico.setNome(request.nome());
        tecnico.setEmail(normalize(request.email()));
        tecnico.setSenha(encoder.encode(request.senha()));
        tecnico.setTelefone(request.telefone());
        tecnico.setEspecialidade(request.especialidade());
        return tecnicos.save(tecnico);
    }

    private void validar(UsuarioRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do usuario sao obrigatorios.");
        }
        if (isBlank(request.nome())) {
            throw new IllegalArgumentException("Nome e obrigatorio.");
        }
        String email = normalize(request.email());
        if (isBlank(email) || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalido.");
        }
        if (request.senha() == null || request.senha().length() < 8) {
            throw new IllegalArgumentException("Senha deve ter pelo menos 8 caracteres.");
        }
        if (administradores.findByEmail(email).isPresent()
                || operadores.findByEmail(email).isPresent()
                || tecnicos.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email ja cadastrado.");
        }
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
