package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.port.in.CampanhaUseCase;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;

import java.math.BigDecimal;
import java.util.List;

public class CampanhaService implements CampanhaUseCase {

    private final CampanhaRepositoryPort campanhaRepository;
    private final OfertaRepositoryPort ofertaRepository;

    public CampanhaService(CampanhaRepositoryPort campanhaRepository, OfertaRepositoryPort ofertaRepository) {
        this.campanhaRepository = campanhaRepository;
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    public Campanha cadastrar(Campanha campanha) {
        validar(campanha);
        campanha.setId(null);
        return preencherTotal(campanhaRepository.save(campanha));
    }

    @Override
    public Campanha atualizar(Long id, Campanha campanha) {
        Campanha existente = buscarPorId(id);
        validar(campanha);
        existente.setNome(campanha.getNome());
        existente.setDescricao(campanha.getDescricao());
        existente.setMeta(campanha.getMeta());
        existente.setDataInicio(campanha.getDataInicio());
        existente.setDataFim(campanha.getDataFim());
        existente.setObservacao(campanha.getObservacao());
        return preencherTotal(campanhaRepository.save(existente));
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        campanhaRepository.deleteById(id);
    }

    @Override
    public Campanha buscarPorId(Long id) {
        Campanha campanha = campanhaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Campanha", id));
        return preencherTotal(campanha);
    }

    @Override
    public List<Campanha> listar() {
        return campanhaRepository.findAll().stream().map(this::preencherTotal).toList();
    }

    private Campanha preencherTotal(Campanha campanha) {
        BigDecimal total = campanha.getId() == null ? null : ofertaRepository.somarPorCampanha(campanha.getId());
        campanha.setTotalArrecadado(total == null ? BigDecimal.ZERO : total);
        return campanha;
    }

    private void validar(Campanha campanha) {
        if (campanha.getNome() == null || campanha.getNome().isBlank()) {
            throw new NegocioException("Nome da campanha é obrigatório");
        }
        if (campanha.getMeta() == null || campanha.getMeta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("Meta deve ser maior que zero");
        }
        if (campanha.getDataInicio() == null || campanha.getDataFim() == null) {
            throw new NegocioException("Período da campanha (início e fim) é obrigatório");
        }
        if (campanha.getDataFim().isBefore(campanha.getDataInicio())) {
            throw new NegocioException("Data final não pode ser anterior à data inicial");
        }
    }
}
