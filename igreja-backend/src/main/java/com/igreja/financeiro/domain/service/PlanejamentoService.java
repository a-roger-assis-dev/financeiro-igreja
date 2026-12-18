package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.*;
import com.igreja.financeiro.domain.port.in.PlanejamentoUseCase;
import com.igreja.financeiro.domain.port.out.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class PlanejamentoService implements PlanejamentoUseCase {

    private final PlanejamentoOrcamentoRepositoryPort planejamentoRepository;
    private final ItemPlanejamentoRepositoryPort itemRepository;
    private final DizimoRepositoryPort dizimoRepository;
    private final OfertaRepositoryPort ofertaRepository;
    private final DespesaRepositoryPort despesaRepository;

    public PlanejamentoService(PlanejamentoOrcamentoRepositoryPort planejamentoRepository,
                               ItemPlanejamentoRepositoryPort itemRepository,
                               DizimoRepositoryPort dizimoRepository,
                               OfertaRepositoryPort ofertaRepository,
                               DespesaRepositoryPort despesaRepository) {
        this.planejamentoRepository = planejamentoRepository;
        this.itemRepository = itemRepository;
        this.dizimoRepository = dizimoRepository;
        this.ofertaRepository = ofertaRepository;
        this.despesaRepository = despesaRepository;
    }

    @Override
    public PlanejamentoOrcamento cadastrar(PlanejamentoOrcamento planejamento) {
        validarPlanejamento(planejamento);
        planejamento.setId(null);
        return planejamentoRepository.save(planejamento);
    }

    @Override
    public PlanejamentoOrcamento atualizar(Long id, PlanejamentoOrcamento planejamento) {
        PlanejamentoOrcamento existente = buscarPorId(id);
        validarPlanejamento(planejamento);
        existente.setAno(planejamento.getAno());
        existente.setNome(planejamento.getNome());
        existente.setObservacao(planejamento.getObservacao());
        return planejamentoRepository.save(existente);
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        itemRepository.deleteByPlanejamentoId(id);
        planejamentoRepository.deleteById(id);
    }

    @Override
    public PlanejamentoOrcamento buscarPorId(Long id) {
        return planejamentoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Planejamento orçamentário", id));
    }

    @Override
    public List<PlanejamentoOrcamento> listar() {
        return planejamentoRepository.findAll();
    }

    @Override
    public ItemPlanejamento cadastrarItem(Long planejamentoId, ItemPlanejamento item) {
        PlanejamentoOrcamento planejamento = buscarPorId(planejamentoId);
        validarItem(item);
        item.setId(null);
        item.setPlanejamentoId(planejamentoId);
        return preencherRealizado(planejamento, itemRepository.save(item));
    }

    @Override
    public ItemPlanejamento atualizarItem(Long planejamentoId, Long itemId, ItemPlanejamento item) {
        PlanejamentoOrcamento planejamento = buscarPorId(planejamentoId);
        ItemPlanejamento existente = buscarItemDoPlanejamento(planejamentoId, itemId);
        validarItem(item);
        existente.setTipo(item.getTipo());
        existente.setCategoriaReceita(item.getCategoriaReceita());
        existente.setCategoriaDespesa(item.getCategoriaDespesa());
        existente.setDescricao(item.getDescricao());
        existente.setValorPrevisto(item.getValorPrevisto());
        existente.setValorRealizadoInformado(item.getValorRealizadoInformado());
        existente.setObservacao(item.getObservacao());
        return preencherRealizado(planejamento, itemRepository.save(existente));
    }

    @Override
    public void excluirItem(Long planejamentoId, Long itemId) {
        buscarPorId(planejamentoId);
        buscarItemDoPlanejamento(planejamentoId, itemId);
        itemRepository.deleteById(itemId);
    }

    @Override
    public List<ItemPlanejamento> listarItens(Long planejamentoId) {
        PlanejamentoOrcamento planejamento = buscarPorId(planejamentoId);
        List<ItemPlanejamento> itens = new java.util.ArrayList<>(itemRepository.findByPlanejamentoId(planejamentoId));
        itens.forEach(item -> preencherRealizado(planejamento, item));
        itens.sort(Comparator.comparing(ItemPlanejamento::getTipo)
                .thenComparing(ItemPlanejamento::getDescricao, String.CASE_INSENSITIVE_ORDER));
        return itens;
    }

    private ItemPlanejamento buscarItemDoPlanejamento(Long planejamentoId, Long itemId) {
        ItemPlanejamento item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NaoEncontradoException("Item do planejamento", itemId));
        if (!planejamentoId.equals(item.getPlanejamentoId())) {
            throw new NegocioException("Item não pertence a este planejamento");
        }
        return item;
    }

    /** Realizado: manual informado tem prioridade; senão, soma os lançamentos reais do ano. */
    private ItemPlanejamento preencherRealizado(PlanejamentoOrcamento planejamento, ItemPlanejamento item) {
        if (item.getValorRealizadoInformado() != null) {
            item.setValorRealizado(item.getValorRealizadoInformado());
            return item;
        }
        LocalDate inicio = LocalDate.of(planejamento.getAno(), 1, 1);
        LocalDate fim = LocalDate.of(planejamento.getAno(), 12, 31);
        BigDecimal realizado;
        if (item.getTipo() == TipoItemOrcamento.RECEITA) {
            realizado = switch (item.getCategoriaReceita()) {
                case DIZIMOS -> nz(dizimoRepository.somar(inicio, fim));
                case OFERTAS -> nz(ofertaRepository.somar(inicio, fim));
                case OUTRAS_RECEITAS -> BigDecimal.ZERO;
                case null -> BigDecimal.ZERO;
            };
        } else {
            realizado = despesaRepository.findAll(inicio, fim, item.getCategoriaDespesa(), null, null).stream()
                    .map(Despesa::getValor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        item.setValorRealizado(realizado);
        return item;
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private void validarPlanejamento(PlanejamentoOrcamento planejamento) {
        if (planejamento.getAno() < 2000 || planejamento.getAno() > 2100) {
            throw new NegocioException("Ano do planejamento é obrigatório (2000 a 2100)");
        }
        if (planejamento.getNome() == null || planejamento.getNome().isBlank()) {
            throw new NegocioException("Nome do planejamento é obrigatório");
        }
    }

    private void validarItem(ItemPlanejamento item) {
        if (item.getTipo() == null) {
            throw new NegocioException("Tipo do item (receita ou despesa) é obrigatório");
        }
        if (item.getTipo() == TipoItemOrcamento.RECEITA && item.getCategoriaReceita() == null) {
            throw new NegocioException("Categoria da receita é obrigatória");
        }
        if (item.getTipo() == TipoItemOrcamento.DESPESA && item.getCategoriaDespesa() == null) {
            throw new NegocioException("Categoria da despesa é obrigatória");
        }
        if (item.getDescricao() == null || item.getDescricao().isBlank()) {
            throw new NegocioException("Descrição do item é obrigatória");
        }
        if (item.getValorPrevisto() == null || item.getValorPrevisto().compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Valor previsto é obrigatório e não pode ser negativo");
        }
        if (item.getValorRealizadoInformado() != null
                && item.getValorRealizadoInformado().compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Valor realizado não pode ser negativo");
        }
        // Normaliza a categoria do outro tipo para null
        if (item.getTipo() == TipoItemOrcamento.RECEITA) {
            item.setCategoriaDespesa(null);
        } else {
            item.setCategoriaReceita(null);
        }
    }
}
