package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.AcaoAuditoria;
import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.port.in.DizimoUseCase;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.service.AuditoriaService;
import com.igreja.financeiro.domain.util.ComprovanteValidator;
import com.igreja.financeiro.domain.util.FechamentoValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DizimoService implements DizimoUseCase {

    private final DizimoRepositoryPort dizimoRepository;
    private final MembroRepositoryPort membroRepository;
    private final ArmazenamentoComprovantePort comprovantes;
    /** Trava do mês fechado (null nos testes antigos). */
    private final FechamentoRepositoryPort fechamentos;
    /** Auditoria de criação/alteração/exclusão (null nos testes antigos). */
    private final AuditoriaService auditoria;

    public DizimoService(DizimoRepositoryPort dizimoRepository, MembroRepositoryPort membroRepository,
                         ArmazenamentoComprovantePort comprovantes) {
        this(dizimoRepository, membroRepository, comprovantes, null, null);
    }

    public DizimoService(DizimoRepositoryPort dizimoRepository, MembroRepositoryPort membroRepository,
                         ArmazenamentoComprovantePort comprovantes, FechamentoRepositoryPort fechamentos) {
        this(dizimoRepository, membroRepository, comprovantes, fechamentos, null);
    }

    public DizimoService(DizimoRepositoryPort dizimoRepository, MembroRepositoryPort membroRepository,
                         ArmazenamentoComprovantePort comprovantes, FechamentoRepositoryPort fechamentos,
                         AuditoriaService auditoria) {
        this.dizimoRepository = dizimoRepository;
        this.membroRepository = membroRepository;
        this.comprovantes = comprovantes;
        this.fechamentos = fechamentos;
        this.auditoria = auditoria;
    }

    @Override
    public Dizimo cadastrar(Dizimo dizimo) {
        validar(dizimo);
        dizimo.setId(null);
        Dizimo salvo = dizimoRepository.save(dizimo);
        if (auditoria != null) {
            auditoria.registrarCriacao(EntidadeAuditoria.DIZIMO, salvo.getId(), snapshot(salvo));
        }
        return salvo;
    }

    @Override
    public Dizimo atualizar(Long id, Dizimo dizimo) {
        Dizimo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        validar(dizimo);
        Map<String, Object> antes = snapshot(existente);
        existente.setMembroId(dizimo.getMembroId());
        existente.setValor(dizimo.getValor());
        existente.setFormaPagamento(dizimo.getFormaPagamento());
        existente.setData(dizimo.getData());
        existente.setObservacao(dizimo.getObservacao());
        Dizimo salvo = dizimoRepository.save(existente);
        if (auditoria != null) {
            auditoria.registrarAlteracao(EntidadeAuditoria.DIZIMO, id, antes, snapshot(salvo));
        }
        return salvo;
    }

    @Override
    public void excluir(Long id) {
        Dizimo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        Map<String, Object> valores = snapshot(existente);
        dizimoRepository.deleteById(id);
        comprovantes.excluir(existente.getComprovanteCaminho());
        if (auditoria != null) {
            auditoria.registrarExclusao(EntidadeAuditoria.DIZIMO, id, valores);
        }
    }

    @Override
    public Dizimo anexarComprovante(Long id, String nomeOriginal, String tipo, byte[] conteudo) {
        Dizimo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        var processado = ComprovanteValidator.processar(conteudo, nomeOriginal, tipo);
        String caminhoAntigo = existente.getComprovanteCaminho();
        String nomeAntigo = existente.getComprovanteNome();
        String caminho = comprovantes.salvar("dizimos", id, processado.nome(), processado.conteudo());
        existente.setComprovanteNome(processado.nome());
        existente.setComprovanteTipo(processado.tipo());
        existente.setComprovanteCaminho(caminho);
        existente.setComprovanteTamanho((long) processado.conteudo().length);
        Dizimo salvo = dizimoRepository.save(existente);
        comprovantes.excluir(caminhoAntigo);
        if (auditoria != null) {
            auditoria.registrarComprovante(EntidadeAuditoria.DIZIMO, id,
                    AcaoAuditoria.ANEXAR_COMPROVANTE, nomeAntigo, processado.nome());
        }
        return salvo;
    }

    @Override
    public void removerComprovante(Long id) {
        Dizimo existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        String caminho = existente.getComprovanteCaminho();
        String nomeAntigo = existente.getComprovanteNome();
        existente.setComprovanteNome(null);
        existente.setComprovanteTipo(null);
        existente.setComprovanteCaminho(null);
        existente.setComprovanteTamanho(null);
        dizimoRepository.save(existente);
        comprovantes.excluir(caminho);
        if (auditoria != null) {
            auditoria.registrarComprovante(EntidadeAuditoria.DIZIMO, id,
                    AcaoAuditoria.REMOVER_COMPROVANTE, nomeAntigo, null);
        }
    }

    @Override
    public Optional<ComprovanteArquivo> buscarComprovante(Long id) {
        Dizimo existente = buscarPorId(id);
        if (!existente.temComprovante()) {
            return Optional.empty();
        }
        return Optional.of(new ComprovanteArquivo(
                comprovantes.ler(existente.getComprovanteCaminho()),
                existente.getComprovanteNome(), existente.getComprovanteTipo()));
    }

    @Override
    public Dizimo buscarPorId(Long id) {
        return dizimoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Dízimo", id));
    }

    @Override
    public List<Dizimo> listar(LocalDate inicio, LocalDate fim, Long membroId, FormaPagamento formaPagamento) {
        List<Dizimo> lista = new ArrayList<>(dizimoRepository.findAll(inicio, fim, membroId, formaPagamento));
        // Ordem da grade/relatório: data crescente; mesma data, nome do membro A-Z.
        Map<Long, String> nomes = new HashMap<>();
        membroRepository.findAll(null).forEach(m -> nomes.put(m.getId(), m.getNome()));
        lista.sort(Comparator
                .comparing(Dizimo::getData, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(d -> nomes.getOrDefault(d.getMembroId(), ""), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Dizimo::getId, Comparator.nullsLast(Comparator.naturalOrder())));
        return lista;
    }

    @Override
    public Pagina<Dizimo> listarPaginado(LocalDate inicio, LocalDate fim, Long membroId,
                                         FormaPagamento formaPagamento, int pagina, int tamanho) {
        if (pagina < 0) {
            throw new NegocioException("Número da página não pode ser negativo");
        }
        if (tamanho <= 0) {
            throw new NegocioException("Tamanho da página deve ser positivo");
        }
        List<Dizimo> todos = listar(inicio, fim, membroId, formaPagamento);
        long total = todos.size();
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamanho);
        // Página além do fim (ex.: após exclusão do último item) volta para a última válida.
        int paginaEfetiva = totalPaginas == 0 ? 0 : Math.min(pagina, totalPaginas - 1);
        int inicioPagina = Math.min(paginaEfetiva * tamanho, todos.size());
        int fimPagina = Math.min(inicioPagina + tamanho, todos.size());
        return new Pagina<>(new ArrayList<>(todos.subList(inicioPagina, fimPagina)),
                paginaEfetiva, tamanho, total, totalPaginas);
    }

    /** Valores do dízimo para a auditoria (compara antes × depois na alteração). */
    private Map<String, Object> snapshot(Dizimo d) {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("membroId", d.getMembroId());
        valores.put("valor", d.getValor());
        valores.put("formaPagamento", d.getFormaPagamento());
        valores.put("data", d.getData());
        valores.put("observacao", d.getObservacao());
        return valores;
    }

    private void validar(Dizimo dizimo) {
        if (dizimo.getMembroId() == null) {
            throw new NegocioException("Dízimo deve estar vinculado a um membro");
        }
        membroRepository.findById(dizimo.getMembroId())
                .orElseThrow(() -> new NaoEncontradoException("Membro", dizimo.getMembroId()));
        if (dizimo.getValor() == null || dizimo.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Valor do dízimo deve ser maior que zero");
        }
        if (dizimo.getFormaPagamento() == null) {
            throw new NegocioException("Forma de pagamento é obrigatória (PIX ou Dinheiro)");
        }
        if (dizimo.getData() == null) {
            throw new NegocioException("Data do dízimo é obrigatória");
        }
        FechamentoValidator.garantirMesAberto(fechamentos, dizimo.getData());
    }
}
