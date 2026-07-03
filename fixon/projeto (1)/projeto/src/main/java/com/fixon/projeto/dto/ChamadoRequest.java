package com.fixon.projeto.dto;

import com.fixon.projeto.Enums.PrioridadeChamado;

public record ChamadoRequest(
        Long operadorId,
        String setor,
        String maquina,
        String categoria,
        PrioridadeChamado prioridade,
        String descricao,
        String imagem) {
}
