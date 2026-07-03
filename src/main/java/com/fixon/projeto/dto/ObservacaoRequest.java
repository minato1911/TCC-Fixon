package com.fixon.projeto.dto;

import com.fixon.projeto.Enums.TipoObservacao;

public record ObservacaoRequest(Long tecnicoId, TipoObservacao tipo, String observacao) {
}
