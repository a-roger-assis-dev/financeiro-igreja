package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.port.in.PatrimonioUseCase;
import com.igreja.financeiro.domain.port.out.PatrimonioRepositoryPort;

import java.math.BigDecimal;
import java.util.List;

public class PatrimonioService implements PatrimonioUseCase {

    private final PatrimonioRepositoryPort repositoryPort;

    public PatrimonioService(PatrimonioRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Patrimonio cadastrar(Patrimonio patrimonio) {
        validar(patrimonio, null);
        patrimonio.setId(null);
        return repositoryPort.save(patrimonio);
    }

    @Override
    public Patrimonio atualizar(Long id, Patrimonio patrimonio) {
        Patrimonio existente = buscarPorId(id);
        validar(patrimonio, id);
        copiar(patrimonio, existente);
        return repositoryPort.save(existente);
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        repositoryPort.deleteById(id);
    }

    @Override
    public Patrimonio buscarPorId(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Patrimônio", id));
    }

    @Override
    public List<Patrimonio> listar(String busca, CategoriaPatrimonio categoria, SituacaoPatrimonio situacao) {
        return repositoryPort.findAll(busca, categoria, situacao);
    }

    private void copiar(Patrimonio origem, Patrimonio destino) {
        destino.setDescricao(origem.getDescricao());
        destino.setCategoria(origem.getCategoria());
        destino.setQuantidade(origem.getQuantidade());
        destino.setValorUnitario(origem.getValorUnitario());
        destino.setDataAquisicao(origem.getDataAquisicao());
        destino.setSituacao(origem.getSituacao());
        destino.setLocalizacao(origem.getLocalizacao());
        destino.setResponsavel(origem.getResponsavel());
        destino.setNumeroPatrimonio(origem.getNumeroPatrimonio());
        destino.setObservacao(origem.getObservacao());
    }

    private void validar(Patrimonio patrimonio, Long idAtual) {
        if (patrimonio.getDescricao() == null || patrimonio.getDescricao().isBlank()) {
            throw new NegocioException("Descrição do bem é obrigatória");
        }
        if (patrimonio.getCategoria() == null) {
            throw new NegocioException("Categoria do bem é obrigatória");
        }
        if (patrimonio.getQuantidade() < 1) {
            throw new NegocioException("Quantidade deve ser pelo menos 1");
        }
        if (patrimonio.getValorUnitario() == null || patrimonio.getValorUnitario().compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Valor unitário é obrigatório e não pode ser negativo");
        }
        if (patrimonio.getSituacao() == null) {
            patrimonio.setSituacao(SituacaoPatrimonio.BOM);
        }
        String numero = patrimonio.getNumeroPatrimonio();
        if (numero != null && !numero.isBlank()
                && repositoryPort.existsByNumeroPatrimonioIgnoreCase(numero.trim())
                && !mesmoNumero(idAtual, numero)) {
            throw new NegocioException("Já existe um bem com este número de patrimônio");
        }
    }

    private boolean mesmoNumero(Long idAtual, String numero) {
        if (idAtual == null) {
            return false;
        }
        return repositoryPort.findById(idAtual)
                .map(p -> p.getNumeroPatrimonio() != null && p.getNumeroPatrimonio().equalsIgnoreCase(numero.trim()))
                .orElse(false);
    }
}
