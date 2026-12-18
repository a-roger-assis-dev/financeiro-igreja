package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.DizimoPaginaResponse;
import com.igreja.financeiro.adapter.in.web.dto.DizimoRequest;
import com.igreja.financeiro.adapter.in.web.dto.DizimoResponse;
import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.port.in.DizimoUseCase;
import com.igreja.financeiro.domain.port.in.MembroUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dizimos")
public class DizimoController {

    private final DizimoUseCase useCase;
    private final MembroUseCase membroUseCase;

    public DizimoController(DizimoUseCase useCase, MembroUseCase membroUseCase) {
        this.useCase = useCase;
        this.membroUseCase = membroUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DizimoResponse cadastrar(@Valid @RequestBody DizimoRequest request) {
        return toResponse(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public DizimoResponse atualizar(@PathVariable Long id, @Valid @RequestBody DizimoRequest request) {
        return toResponse(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public DizimoResponse buscarPorId(@PathVariable Long id) {
        return toResponse(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<DizimoResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        return useCase.listar(inicio, fim, membroId, formaPagamento).stream().map(this::toResponse).toList();
    }

    /** Lista paginada (10 por página na tela), igual à de membros; totalValor = soma de todos os filtrados. */
    @GetMapping("/paginado")
    public DizimoPaginaResponse listarPaginado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) FormaPagamento formaPagamento,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        var paginaDizimos = useCase.listarPaginado(inicio, fim, membroId, formaPagamento, pagina, tamanho);
        BigDecimal totalValor = useCase.listar(inicio, fim, membroId, formaPagamento).stream()
                .map(d -> d.getValor() == null ? BigDecimal.ZERO : d.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return DizimoPaginaResponse.from(paginaDizimos, this::toResponse, totalValor);
    }

    /** Anexa (ou substitui) o comprovante PIX (PDF/imagem) deste dízimo. */
    @PostMapping(value = "/{id}/comprovante", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DizimoResponse anexarComprovante(@PathVariable Long id,
                                            @RequestParam("arquivo") MultipartFile arquivo) throws IOException {
        return toResponse(useCase.anexarComprovante(id, arquivo.getOriginalFilename(),
                arquivo.getContentType(), arquivo.getBytes()));
    }

    @GetMapping("/{id}/comprovante")
    public ResponseEntity<byte[]> baixarComprovante(@PathVariable Long id) {
        ComprovanteArquivo arquivo = useCase.buscarComprovante(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comprovante não encontrado"));
        String nome = arquivo.nome() == null ? "comprovante" : arquivo.nome();
        String tipo = arquivo.tipo() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : arquivo.tipo();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(tipo))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename*=UTF-8''" + URLEncoder.encode(nome, StandardCharsets.UTF_8).replace("+", "%20"))
                .body(arquivo.conteudo());
    }

    @DeleteMapping("/{id}/comprovante")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerComprovante(@PathVariable Long id) {
        useCase.removerComprovante(id);
    }

    private Dizimo toModel(DizimoRequest r) {
        return new Dizimo(null, r.membroId(), r.valor(), r.formaPagamento(), r.data(), r.observacao());
    }

    private DizimoResponse toResponse(Dizimo d) {
        String nome = d.getMembroId() == null ? null
                : membroUseCase.buscarPorId(d.getMembroId()).getNome();
        return DizimoResponse.from(d, nome);
    }
}
