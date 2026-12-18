package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.OfertaPaginaResponse;
import com.igreja.financeiro.adapter.in.web.dto.OfertaRequest;
import com.igreja.financeiro.adapter.in.web.dto.OfertaResponse;
import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.in.CampanhaUseCase;
import com.igreja.financeiro.domain.port.in.MembroUseCase;
import com.igreja.financeiro.domain.port.in.OfertaUseCase;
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
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final OfertaUseCase useCase;
    private final MembroUseCase membroUseCase;
    private final CampanhaUseCase campanhaUseCase;

    public OfertaController(OfertaUseCase useCase, MembroUseCase membroUseCase, CampanhaUseCase campanhaUseCase) {
        this.useCase = useCase;
        this.membroUseCase = membroUseCase;
        this.campanhaUseCase = campanhaUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfertaResponse cadastrar(@Valid @RequestBody OfertaRequest request) {
        return toResponse(useCase.cadastrar(toModel(request)));
    }

    @PutMapping("/{id}")
    public OfertaResponse atualizar(@PathVariable Long id, @Valid @RequestBody OfertaRequest request) {
        return toResponse(useCase.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        useCase.excluir(id);
    }

    @GetMapping("/{id}")
    public OfertaResponse buscarPorId(@PathVariable Long id) {
        return toResponse(useCase.buscarPorId(id));
    }

    @GetMapping
    public List<OfertaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) TipoOferta tipo,
            @RequestParam(required = false) Long campanhaId,
            @RequestParam(required = false) Boolean semCampanha,
            @RequestParam(required = false) FormaPagamento formaPagamento) {
        return useCase.listar(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento).stream().map(this::toResponse).toList();
    }

    /** Lista paginada (10 por página na tela), igual à de dízimos; totalValor = soma de todas as filtradas. */
    @GetMapping("/paginado")
    public OfertaPaginaResponse listarPaginado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long membroId,
            @RequestParam(required = false) TipoOferta tipo,
            @RequestParam(required = false) Long campanhaId,
            @RequestParam(required = false) Boolean semCampanha,
            @RequestParam(required = false) FormaPagamento formaPagamento,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        var paginaOfertas = useCase.listarPaginado(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento, pagina, tamanho);
        BigDecimal totalValor = useCase.listar(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento).stream()
                .map(o -> o.getValor() == null ? BigDecimal.ZERO : o.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return OfertaPaginaResponse.from(paginaOfertas, this::toResponse, totalValor);
    }

    /** Anexa (ou substitui) o comprovante PIX (PDF/imagem) desta oferta. */
    @PostMapping(value = "/{id}/comprovante", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OfertaResponse anexarComprovante(@PathVariable Long id,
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

    private Oferta toModel(OfertaRequest r) {
        Oferta oferta = new Oferta(null, r.membroId(), r.tipo(), r.valor(), r.formaPagamento(), r.data(), r.observacao());
        oferta.setCampanhaId(r.campanhaId());
        oferta.setContabilizarDashboard(r.contabilizarDashboard() == null || r.contabilizarDashboard());
        return oferta;
    }

    private OfertaResponse toResponse(Oferta o) {
        String nome = o.getMembroId() == null ? null
                : membroUseCase.buscarPorId(o.getMembroId()).getNome();
        String campanhaNome = o.getCampanhaId() == null ? null
                : campanhaUseCase.buscarPorId(o.getCampanhaId()).getNome();
        return OfertaResponse.from(o, nome, campanhaNome);
    }
}
