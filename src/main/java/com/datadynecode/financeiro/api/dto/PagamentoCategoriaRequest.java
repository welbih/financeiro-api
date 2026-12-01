package com.datadynecode.financeiro.api.dto;

import java.time.LocalDate;
import java.time.YearMonth;
import com.datadynecode.financeiro.api.model.TipoLancamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PagamentoCategoriaRequest(@NotNull YearMonth mesFechamento,
    @Positive Long categoriaId, @NotNull TipoLancamento tipoLancamento, LocalDate data) {}
