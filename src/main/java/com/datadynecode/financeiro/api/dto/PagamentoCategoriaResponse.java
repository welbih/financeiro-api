package com.datadynecode.financeiro.api.dto;

import java.time.LocalDate;

public record PagamentoCategoriaResponse(int quantidadePagos, LocalDate dataPagamento) {}
