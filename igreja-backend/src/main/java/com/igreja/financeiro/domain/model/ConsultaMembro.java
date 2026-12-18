package com.igreja.financeiro.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Resultado consolidado da consulta por membro: tudo que está vinculado a ele —
 * dízimos, ofertas e despesas (estas últimas só quando o membro foi vincular na despesa).
 */
public record ConsultaMembro(
        Membro membro,
        List<Dizimo> dizimos,
        List<DetalheOferta> ofertas,
        List<DetalheDespesa> despesas,
        /** Período do filtro da consulta (null = sem filtro na ponta). */
        LocalDate inicio,
        LocalDate fim
) {
}
