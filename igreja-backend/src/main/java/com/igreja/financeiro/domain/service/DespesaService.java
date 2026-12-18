package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CategoriaDespesa;
import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.EntidadeAuditoria;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.port.in.DespesaUseCase;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.ReciboRepositoryPort;
import com.igreja.financeiro.domain.service.AuditoriaService;
import com.igreja.financeiro.domain.util.FechamentoValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DespesaService implements DespesaUseCase {

    private final DespesaRepositoryPort despesaRepository;
    /** Usado só para validar o vínculo opcional com membro (null nos testes antigos). */
    private final MembroRepositoryPort membroRepository;
    /** Usado só para validar o vínculo opcional com recibo (null nos testes antigos). */
    private final ReciboRepositoryPort reciboRepository;
    /** Trava do mês fechado (null nos testes antigos). */
    private final FechamentoRepositoryPort fechamentos;
    /** Auditoria de criação/alteração/exclusão (null nos testes antigos). */
    private final AuditoriaService auditoria;

    public DespesaService(DespesaRepositoryPort despesaRepository) {
        this(despesaRepository, null, null, null, null);
    }

    public DespesaService(DespesaRepositoryPort despesaRepository, MembroRepositoryPort membroRepository) {
        this(despesaRepository, membroRepository, null, null, null);
    }

    public DespesaService(DespesaRepositoryPort despesaRepository, MembroRepositoryPort membroRepository,
                          ReciboRepositoryPort reciboRepository) {
        this(despesaRepository, membroRepository, reciboRepository, null, null);
    }

    public DespesaService(DespesaRepositoryPort despesaRepository, MembroRepositoryPort membroRepository,
                          ReciboRepositoryPort reciboRepository, FechamentoRepositoryPort fechamentos) {
        this(despesaRepository, membroRepository, reciboRepository, fechamentos, null);
    }

    public DespesaService(DespesaRepositoryPort despesaRepository, MembroRepositoryPort membroRepository,
                          ReciboRepositoryPort reciboRepository, FechamentoRepositoryPort fechamentos,
                          AuditoriaService auditoria) {
        this.despesaRepository = despesaRepository;
        this.membroRepository = membroRepository;
        this.reciboRepository = reciboRepository;
        this.fechamentos = fechamentos;
        this.auditoria = auditoria;
    }

    @Override
    public Despesa cadastrar(Despesa despesa) {
        validar(despesa);
        normalizarPagamento(despesa);
        despesa.setId(null);
        Despesa salva = despesaRepository.save(despesa);
        if (auditoria != null) {
            auditoria.registrarCriacao(EntidadeAuditoria.DESPESA, salva.getId(), snapshot(salva));
        }
        return salva;
    }

    @Override
    public Despesa atualizar(Long id, Despesa despesa) {
        Despesa existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        validar(despesa);
        Map<String, Object> antes = snapshot(existente);
        existente.setDescricao(despesa.getDescricao());
        existente.setCategoria(despesa.getCategoria());
        existente.setValor(despesa.getValor());
        existente.setFormaPagamento(despesa.getFormaPagamento());
        existente.setData(despesa.getData());
        existente.setObservacao(despesa.getObservacao());
        existente.setDataVencimento(despesa.getDataVencimento());
        existente.setPaga(despesa.isPaga());
        existente.setDataPagamento(despesa.getDataPagamento());
        existente.setMembroId(despesa.getMembroId());
        existente.setReciboId(despesa.getReciboId());
        existente.setTipoOfertaUtilizada(despesa.getTipoOfertaUtilizada());
        normalizarPagamento(existente);
        Despesa salva = despesaRepository.save(existente);
        if (auditoria != null) {
            auditoria.registrarAlteracao(EntidadeAuditoria.DESPESA, id, antes, snapshot(salva));
        }
        return salva;
    }

    @Override
    public void excluir(Long id) {
        Despesa existente = buscarPorId(id);
        FechamentoValidator.garantirMesAberto(fechamentos, existente.getData());
        Map<String, Object> valores = snapshot(existente);
        despesaRepository.deleteById(id);
        if (auditoria != null) {
            auditoria.registrarExclusao(EntidadeAuditoria.DESPESA, id, valores);
        }
    }

    @Override
    public Despesa buscarPorId(Long id) {
        return despesaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Despesa", id));
    }

    @Override
    public List<Despesa> listar(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento) {
        return despesaRepository.findAll(inicio, fim, categoria, paga, formaPagamento);
    }

    @Override
    public Pagina<Despesa> listarPaginado(LocalDate inicio, LocalDate fim, CategoriaDespesa categoria, Boolean paga,
                                          FormaPagamento formaPagamento, int pagina, int tamanho) {
        if (pagina < 0) {
            throw new NegocioException("Número da página não pode ser negativo");
        }
        if (tamanho <= 0) {
            throw new NegocioException("Tamanho da página deve ser positivo");
        }
        List<Despesa> todos = listar(inicio, fim, categoria, paga, formaPagamento);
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
    public List<Despesa> listarVencendoHoje() {
        // Dashboard so precisa de lembrete para contas ainda nao pagas
        return despesaRepository.findByDataVencimento(LocalDate.now()).stream()
                .filter(despesa -> !despesa.isPaga())
                .toList();
    }

    @Override
    public List<Despesa> listarVencidas() {
        return despesaRepository.findVencidasNaoPagasAntesDe(LocalDate.now());
    }

    @Override
    public List<Despesa> listarVencendoEmAte5Dias() {
        LocalDate hoje = LocalDate.now();
        return despesaRepository.findNaoPagasVencendoEntre(hoje, hoje.plusDays(5));
    }

    /** Não paga não tem data de pagamento; paga sem data informada assume hoje. */
    private void normalizarPagamento(Despesa despesa) {
        if (despesa.isPaga()) {
            if (despesa.getDataPagamento() == null) {
                despesa.setDataPagamento(LocalDate.now());
            }
        } else {
            despesa.setDataPagamento(null);
        }
    }

    /** Valores da despesa para a auditoria (compara antes × depois na alteração). */
    private Map<String, Object> snapshot(Despesa d) {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("descricao", d.getDescricao());
        valores.put("categoria", d.getCategoria());
        valores.put("valor", d.getValor());
        valores.put("formaPagamento", d.getFormaPagamento());
        valores.put("data", d.getData());
        valores.put("observacao", d.getObservacao());
        valores.put("dataVencimento", d.getDataVencimento());
        valores.put("paga", d.isPaga());
        valores.put("dataPagamento", d.getDataPagamento());
        valores.put("membroId", d.getMembroId());
        valores.put("reciboId", d.getReciboId());
        valores.put("tipoOfertaUtilizada", d.getTipoOfertaUtilizada());
        return valores;
    }

    private void validar(Despesa despesa) {
        if (despesa.getDescricao() == null || despesa.getDescricao().isBlank()) {
            throw new NegocioException("Descrição da despesa é obrigatória");
        }
        if (despesa.getCategoria() == null) {
            throw new NegocioException("Categoria da despesa é obrigatória");
        }
        if (despesa.getValor() == null || despesa.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Valor da despesa deve ser maior que zero");
        }
        if (despesa.getFormaPagamento() == null) {
            throw new NegocioException("Forma de pagamento é obrigatória (PIX ou Dinheiro)");
        }
        if (despesa.getData() == null) {
            throw new NegocioException("Data da despesa é obrigatória");
        }
        if (despesa.getDataVencimento() == null) {
            throw new NegocioException("Data de vencimento da conta é obrigatória");
        }
        // Vínculo com membro é opcional, mas quando informado o membro precisa existir.
        if (despesa.getMembroId() != null && membroRepository != null
                && membroRepository.findById(despesa.getMembroId()).isEmpty()) {
            throw new NegocioException("Membro vinculado à despesa não encontrado: id=" + despesa.getMembroId());
        }
        // Vínculo com recibo de pagamento é opcional, mas quando informado o recibo precisa existir.
        if (despesa.getReciboId() != null && reciboRepository != null
                && reciboRepository.findById(despesa.getReciboId()).isEmpty()) {
            throw new NegocioException("Recibo vinculado à despesa não encontrado: id=" + despesa.getReciboId());
        }
        FechamentoValidator.garantirMesAberto(fechamentos, despesa.getData());
    }
}
