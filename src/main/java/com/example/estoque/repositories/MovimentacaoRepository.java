package com.example.estoque.repositories;

import com.example.estoque.entities.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
    //EX 6
    @Query("""
SELECT
    m.material.nome,
    m.material.unidadeMedida,

    SUM(
        CASE
            WHEN m.tipoMovimentacao.descricao = 'Entrada'
            THEN m.quantidade
            ELSE 0
        END
    ),

    SUM(
        CASE
            WHEN m.tipoMovimentacao.descricao = 'Saida'
            THEN m.quantidade
            ELSE 0
        END
    ),

    SUM(
        CASE
            WHEN m.tipoMovimentacao.descricao = 'Entrada'
            THEN m.quantidade
            ELSE -m.quantidade
        END
    ),

    SUM(
        CASE
            WHEN m.tipoMovimentacao.descricao = 'Entrada'
            THEN (m.quantidade * m.material.valor_unit)
            ELSE 0
        END
    ),

    SUM(
        CASE
            WHEN m.tipoMovimentacao.descricao = 'Saida'
            THEN (m.quantidade * m.material.valor_unit)
            ELSE 0
        END
    )

FROM Movimentacao m

WHERE m.dtmovimentacao
      BETWEEN :inicio AND :fim

GROUP BY
    m.material.nome,
    m.material.unidadeMedida
""")
    List<Object[]> movimentacaoPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    //EX 7
    @Query("""
        SELECT
            m.material.nome,
            SUM(m.quantidade),
            SUM(m.quantidade * m.material.valor_unit)
        FROM Movimentacao m
        WHERE m.tipoMovimentacao.descricao = 'Saida'
        AND m.dtmovimentacao BETWEEN :inicio AND :fim
        GROUP BY m.material.nome
        ORDER BY SUM(m.quantidade) DESC
    """)
    List<Object[]> maiorSaidaPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}

