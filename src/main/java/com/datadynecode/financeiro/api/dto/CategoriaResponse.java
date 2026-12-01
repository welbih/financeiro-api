package com.datadynecode.financeiro.api.dto;

import com.datadynecode.financeiro.api.model.TipoLancamento;
import java.time.LocalDate;

public record CategoriaResponse(Long id, String nome, TipoLancamento tipoLancamento, Long usuarioId,
    LocalDate dataVencimento, LocalDate dataPrevisaoPagamento) {}
