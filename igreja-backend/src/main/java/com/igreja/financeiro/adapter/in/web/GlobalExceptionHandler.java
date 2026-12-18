package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.domain.exception.ContaBloqueadaException;
import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(NaoEncontradoException ex) {
        return erro(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<Map<String, Object>> regraDeNegocio(NegocioException ex) {
        return erro(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Conta travada por força bruta: 429 (o handler mais específico prevalece sobre NegocioException). */
    @ExceptionHandler(ContaBloqueadaException.class)
    public ResponseEntity<Map<String, Object>> contaBloqueada(ContaBloqueadaException ex) {
        return erro(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridade(DataIntegrityViolationException ex) {
        return erro(HttpStatus.CONFLICT, "Não é possível concluir: registro vinculado ou duplicado (CPF/e-mail ou lançamentos vinculados ao membro)");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacao(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", 400,
                "erro", "Dados inválidos",
                "mensagens", erros,
                "dataHora", LocalDateTime.now().toString()));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> rotaNaoEncontrada(Exception ex) {
        return erro(HttpStatus.NOT_FOUND, "Recurso não encontrado");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(Exception ex) {
        return erro(HttpStatus.BAD_REQUEST, "JSON inválido ou campos com formato incorreto (ex.: valor, data ou enum)");
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, Object>> uploadInvalido(MultipartException ex) {
        return erro(HttpStatus.BAD_REQUEST, "Comprovante inválido ou maior que 3 MB");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> status(ResponseStatusException ex) {
        String mensagem = ex.getReason() == null ? "Recurso não encontrado" : ex.getReason();
        return erro(HttpStatus.valueOf(ex.getStatusCode().value()), mensagem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> inesperado(Exception ex) {
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno: " + ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "erro", mensagem,
                "dataHora", LocalDateTime.now().toString()));
    }
}
