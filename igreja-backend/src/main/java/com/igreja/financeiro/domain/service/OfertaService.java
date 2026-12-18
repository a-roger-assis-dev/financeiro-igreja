package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.AcaoAuditoria;
import com.igreja.financeiro.domain.model.ComprovanteArquivo;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.in.OfertaUseCase;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;
import com.igreja.financeiro.domain.service.AuditoriaService;
import com.igreja.financeiro.domain.util.ComprovanteValidator;
import com.igreja.financeiro.domain.util.FechamentoValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OfertaService implements OfertaUseCase {

    private final OfertaRepositoryPort ofertaRepository;
    private final MembroRepositoryPort membroRepository;
    private final CampanhaRepositoryPort campanhaRepository;
    private final ArmazenamentoComprovantePort comprovantes;
    /** Trava do mês fechado (null nos testes antigos). */
    private final FechamentoRepositoryPort fechamentos;
    /** Auditoria de criação/alteração/exclusão (null nos testes antigos). */
    private final AuditoriaService auditoria;

    public OfertaService(OfertaRepositoryPort ofertaRepository, MembroRepositoryPort membroRepository,
                         CampanhaRepositoryPort campanhaRepository, ArmazenamentoComprovantePort comprovantes) {
        this(ofertaRepository, membroRepository, campanhaRepository, comprovantes, null, null);
    }

    public OfertaService(OfertaRepositoryPort ofertaRepository, MembroRepositoryPort membroRepository,
                         CampanhaRepositoryPort campanhaRepository, ArmazenamentoComprovantePort comprovantes,
                         FechamentoRepositoryPort fechamentos) {
        this(ofertaRepository, membroRepository, campanhaRepository, comprovantes, fechamentos, null);
    }

    public OfertaService(OfertaRepositoryPort ofertaRepository, MembroRepositoryPort membroRepository,
                         CampanhaRepositoryPort campanhaRepository, ArmazenamentoComprovantePort comprovantes,
                         FechamentoRepositoryPort fechamentos, AuditoriaService auditoria) {
        this.ofertaRepository = ofertaRepository;
        this.membroRepository = membroRepository;
        this.campanhaRepository = campanhaRepository;
        this.comprovantes = comprovantes;
        this.fechamentos = fechamentos;
        this.auditoria = auditoria;
    }

    @Override
    public Oferta cadastrar(Oferta oferta) {
        validar(oferta);
        oferta.setId(null);
        Oferta salva = ofertaRepository.save(oferta);
        if (auditoria != null) {
            auditoria.registrarCriacao(EntidadeAuditoria.OFERTA, salva.getId(), snapshot(salva));
        }
        return salva;
    }

    @Override
    public Oferta atualizar(Long id, Oferta oferta) {
        Oferta existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        validar(oferta);
        Map<String, Object> antes = snapshot(existente);
        existente.setMembroId(oferta.getMembroId());
        existente.setTipo(oferta.getTipo());
        existente.setValor(oferta.getValor());
        existente.setFormaPagamento(oferta.getFormaPagamento());
        existente.setData(oferta.getData());
        existente.setObservacao(oferta.getObservacao());
        existente.setCampanhaId(oferta.getCampanhaId());
        existente.setContabilizarDashboard(oferta.isContabilizarDashboard());
        Oferta salva = ofertaRepository.save(existente);
        if (auditoria != null) {
            auditoria.registrarAlteracao(EntidadeAuditoria.OFERTA, id, antes, snapshot(salva));
        }
        return salva;
    }

    @Override
    public void excluir(Long id) {
        Oferta existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        Map<String, Object> valores = snapshot(existente);
        ofertaRepository.deleteById(id);
        comprovantes.excluir(existente.getComprovanteCaminho());
        if (auditoria != null) {
            auditoria.registrarExclusao(EntidadeAuditoria.OFERTA, id, valores);
        }
    }

    @Override
    public Oferta anexarComprovante(Long id, String nomeOriginal, String tipo, byte[] conteudo) {
        Oferta existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        var processado = ComprovanteValidator.processar(conteudo, nomeOriginal, tipo);
        String caminhoAntigo = existente.getComprovanteCaminho();
        String nomeAntigo = existente.getComprovanteNome();
        String caminho = comprovantes.salvar("ofertas", id, processado.nome(), processado.conteudo());
        existente.setComprovanteNome(processado.nome());
        existente.setComprovanteTipo(processado.tipo());
        existente.setComprovanteCaminho(caminho);
        existente.setComprovanteTamanho((long) processado.conteudo().length);
        Oferta salva = ofertaRepository.save(existente);
        comprovantes.excluir(caminhoAntigo);
        if (auditoria != null) {
            auditoria.registrarComprovante(EntidadeAuditoria.OFERTA, id,
                    AcaoAuditoria.ANEXAR_COMPROVANTE, nomeAntigo, processado.nome());
        }
        return salva;
    }

    @Override
    public void removerComprovante(Long id) {
        Oferta existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        String caminho = existente.getComprovanteCaminho();
        String nomeAntigo = existente.getComprovanteNome();
        existente.setComprovanteNome(null);
        existente.setComprovanteTipo(null);
        existente.setComprovanteCaminho(null);
        existente.setComprovanteTamanho(null);
        ofertaRepository.save(existente);
        comprovantes.excluir(caminho);
        if (auditoria != null) {
            auditoria.registrarComprovante(EntidadeAuditoria.OFERTA, id,
                    AcaoAuditoria.REMOVER_COMPROVANTE, nomeAntigo, null);
        }
    }

    @Override
    public Optional<ComprovanteArquivo> buscarComprovante(Long id) {
        Oferta existente = buscarPorId(id);
        if (!existente.temComprovante()) {
            return Optional.empty();
        }
        return Optional.of(new ComprovanteArquivo(
                comprovantes.ler(existente.getComprovanteCaminho()),
                existente.getComprovanteNome(), existente.getComprovanteTipo()));
    }

    @Override
    public Oferta buscarPorId(Long id) {
        return ofertaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Oferta", id));
    }

    @Override
    public List<Oferta> listar(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo,
                               Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) {
        return ofertaRepository.findAll(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento);
    }

    @Override
    public Pagina<Oferta> listarPaginado(LocalDate inicio, LocalDate fim, Long membroId, TipoOferta tipo,
                                         Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento,
                                         int pagina, int tamanho) {
        if (pagina < 0) {
            throw new NegocioException("Número da página não pode ser negativo");
        }
        if (tamanho <= 0) {
            throw new NegocioException("Tamanho da página deve ser positivo");
        }
        List<Oferta> todos = listar(inicio, fim, membroId, tipo, campanhaId, semCampanha, formaPagamento);
        long total = todos.size();
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamanho);
        // Página além do fim (ex.: após exclusão do último item) volta para a última válida.
        int paginaEfetiva = totalPaginas == 0 ? 0 : Math.min(pagina, totalPaginas - 1);
        int inicioPagina = Math.min(paginaEfetiva * tamanho, todos.size());
        int fimPagina = Math.min(inicioPagina + tamanho, todos.size());
        return new Pagina<>(new ArrayList<>(todos.subList(inicioPagina, fimPagina)),
                paginaEfetiva, tamanho, total, totalPaginas);
    }

    @Override
    public List<Oferta> listarPorCampanha(Long campanhaId) {
        campanhaRepository.findById(campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Campanha", campanhaId));
        return ofertaRepository.findByCampanhaId(campanhaId);
    }

    /** Valores da oferta para a auditoria (compara antes × depois na alteração). */
    private Map<String, Object> snapshot(Oferta o) {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("membroId", o.getMembroId());
        valores.put("tipo", o.getTipo());
        valores.put("valor", o.getValor());
        valores.put("formaPagamento", o.getFormaPagamento());
        valores.put("data", o.getData());
        valores.put("observacao", o.getObservacao());
        valores.put("campanhaId", o.getCampanhaId());
        valores.put("contabilizarDashboard", o.isContabilizarDashboard());
        return valores;
    }

    private void validar(Oferta oferta) {
        if (oferta.getMembroId() != null) {
            membroRepository.findById(oferta.getMembroId())
                    .orElseThrow(() -> new NaoEncontradoException("Membro", oferta.getMembroId()));
        }
        if (oferta.getTipo() == null) {
            throw new NegocioException("Tipo da oferta é obrigatório");
        }
        if (oferta.getValor() == null || oferta.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Valor da oferta deve ser maior que zero");
        }
        if (oferta.getFormaPagamento() == null) {
            throw new NegocioException("Forma de pagamento é obrigatória (PIX ou Dinheiro)");
        }
        if (oferta.getData() == null) {
            throw new NegocioException("Data da oferta é obrigatória");
        }
        if (oferta.getCampanhaId() != null) {
            campanhaRepository.findById(oferta.getCampanhaId())
                    .orElseThrow(() -> new NaoEncontradoException("Campanha", oferta.getCampanhaId()));
        }
        FechamentoValidator.garantirMesAberto(fechamentos, oferta.getData());
    }
}
