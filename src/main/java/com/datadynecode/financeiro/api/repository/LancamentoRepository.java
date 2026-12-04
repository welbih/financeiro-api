package com.datadynecode.financeiro.api.repository;

import com.datadynecode.financeiro.api.model.Lancamento;
import java.util.Optional;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.datadynecode.financeiro.api.model.TipoLancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update Lancamento lancamento set lancamento.pago = true, lancamento.dataPagamento = :data
        where lancamento.usuario.id = :usuarioId and lancamento.pago = false
          and lancamento.tipoLancamento = :tipo
          and ((:categoriaId is null and lancamento.categoria is null) or lancamento.categoria.id = :categoriaId)
          and coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento) between :inicio and :fim
        """)
    int pagarPendentesPorCategoria(@Param("usuarioId") Long usuarioId, @Param("categoriaId") Long categoriaId,
        @Param("tipo") TipoLancamento tipo, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim,
        @Param("data") LocalDate data);

    boolean existsByCategoriaId(Long categoriaId);

    Page<Lancamento> findByUsuarioId(Long usuarioId, Pageable pageable);

    Page<Lancamento> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId, Pageable pageable);

    Optional<Lancamento> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("""
        select lancamento from Lancamento lancamento
        left join fetch lancamento.categoria
        where lancamento.usuario.id = :usuarioId
          and coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento) between :inicio and :fim
        order by coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento), lancamento.id
        """)
    List<Lancamento> findPorPeriodo(
        @Param("usuarioId") Long usuarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
        select lancamento from Lancamento lancamento
        left join fetch lancamento.categoria
        where lancamento.usuario.id = :usuarioId and lancamento.categoria.id = :categoriaId
          and coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento) between :inicio and :fim
        order by coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento), lancamento.id
        """)
    List<Lancamento> findPorPeriodoECategoria(@Param("usuarioId") Long usuarioId, @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim, @Param("categoriaId") Long categoriaId);

    @Query("""
        select coalesce(sum(case when lancamento.tipoLancamento = :tipoReceita
            then lancamento.valor else -lancamento.valor end), 0)
        from Lancamento lancamento
        where lancamento.usuario.id = :usuarioId
          and coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento) >= :inicio
          and coalesce(lancamento.dataPrevisaoPagamento, lancamento.dataVencimento) < :fimExclusivo
        """)
    BigDecimal calcularResultadoEntre(@Param("usuarioId") Long usuarioId,
        @Param("inicio") LocalDate inicio, @Param("fimExclusivo") LocalDate fimExclusivo,
        @Param("tipoReceita") TipoLancamento tipoReceita);
}
