package com.igreja.financeiro.domain.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Conta temporariamente bloqueada após tentativas de login inválidas (proteção contra
 * força bruta). O bloqueio dura um período fixo e é liberado automaticamente; a mensagem
 * informa o horário em que volta a valer.
 */
public class ContaBloqueadaException extends NegocioException {

    public ContaBloqueadaException(LocalDateTime liberadoEm, int minutosBloqueio) {
        super("Conta bloqueada por tentativas inválidas de senha até às "
                + liberadoEm.format(DateTimeFormatter.ofPattern("HH:mm"))
                + " (bloqueio de " + minutosBloqueio + " minutos).");
    }
}
