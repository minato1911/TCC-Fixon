package com.fixon.projeto.dto;

import com.fixon.projeto.Enums.StatusMaquina;

public record MaquinaRequest(String codigo, String nome, Long setorId, StatusMaquina status) {
}
