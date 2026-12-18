package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.ReciboRequest;
import com.igreja.financeiro.adapter.in.web.dto.ReciboResponse;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.port.in.ReciboUseCase;
import com.igreja.financeiro.domain.port.out.GeradorRelatorioPdfPort;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recibos")
public class ReciboController {

    private final ReciboUseCase useCase;
    private final GeradorRelatorioPdfPort geradorPdf;

    public ReciboController(ReciboUseCase useCase, GeradorRelatorioPdfPort geradorPdf) {
        this.useCase = useCase;
        this.geradorPdf = geradorPdf;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReciboResponse cadastrar(@Valid @RequestBody ReciboRequest request) {
        return ReciboResponse.from(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public ReciboResponse atualizar(@PathVariable Long id, @Valid @RequestBody ReciboRequest request) {
        return ReciboResponse.from(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public ReciboResponse buscarPorId(@PathVariable Long id) {
        return ReciboResponse.from(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<ReciboResponse> listar() {
        return useCase.listar().stream().map(ReciboResponse::from).toList();
    }

    /** PDF idêntico ao recibo em papel (logo Assembleia de Deus + campos preenchidos). */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> gerarPdf(@PathVariable Long id) {
        Recibo recibo = useCase.buscarPorId(id);
        byte[] pdf = geradorPdf.gerarRecibo(recibo);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("recibo-" + id + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    private Recibo toModel(ReciboRequest r) {
        return new Recibo(null, r.valor(), r.valorExtenso(), r.referenteA(), r.data(), r.nome(), r.rg(), r.cpf());
    }
}
