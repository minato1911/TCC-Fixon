package com.fixon.projeto.dto;

public record UsuarioRequest(
        String nome,
        String email,
        String senha,
        String telefone,
        String especialidade,
        String perfil) {
}
