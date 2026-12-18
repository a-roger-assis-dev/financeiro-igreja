package com.contato.controller;

import com.contato.dto.ContatoRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contatos")
public class ContatoController {

    /**
     * Recebe um objeto JSON com nome e telefone e retorna o mesmo objeto
     * com status HTTP 201 Created.
     *
     * @param contato o contato recebido no corpo da requisicao
     * @return o mesmo contato com status 201
     */
    @PostMapping
    public ResponseEntity<ContatoRequest> criarContato(@RequestBody ContatoRequest contato) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contato);
    }
}
