package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Departamento;
import com.igreja.financeiro.domain.model.DepartamentoResponsavel;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.port.in.DepartamentoUseCase;
import com.igreja.financeiro.domain.port.out.DepartamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

public class DepartamentoService implements DepartamentoUseCase {

    private final DepartamentoRepositoryPort repositoryPort;
    private final MembroRepositoryPort membroRepository;

    public DepartamentoService(DepartamentoRepositoryPort repositoryPort, MembroRepositoryPort membroRepository) {
        this.repositoryPort = repositoryPort;
        this.membroRepository = membroRepository;
    }

    @Override
    public Departamento cadastrar(Departamento departamento) {
        validar(departamento, null);
        departamento.setId(null);
        normalizar(departamento);
        departamento.setResponsaveis(resolverResponsaveis(departamento.getResponsaveis()));
        return repositoryPort.save(departamento);
    }

    @Override
    public Departamento atualizar(Long id, Departamento departamento) {
        Departamento existente = buscarPorId(id);
        validar(departamento, id);
        normalizar(departamento);
        existente.setNome(departamento.getNome());
        existente.setResponsaveis(resolverResponsaveis(departamento.getResponsaveis()));
        existente.setTipoOferta(departamento.getTipoOferta());
        existente.setDescricao(departamento.getDescricao());
        return repositoryPort.save(existente);
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        repositoryPort.deleteById(id);
    }

    @Override
    public Departamento buscarPorId(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Departamento", id));
    }

    @Override
    public List<Departamento> listar() {
        return repositoryPort.findAll();
    }

    /** Resolve os IDs informados em membros cadastrados, removendo duplicados e preservando a ordem. */
    private List<DepartamentoResponsavel> resolverResponsaveis(List<DepartamentoResponsavel> informados) {
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        if (informados != null) {
            informados.stream().filter(Objects::nonNull).map(DepartamentoResponsavel::id)
                    .filter(Objects::nonNull).forEach(ids::add);
        }
        if (ids.isEmpty()) {
            throw new NegocioException("Informe ao menos um responsável");
        }
        List<DepartamentoResponsavel> resolvidos = new ArrayList<>();
        for (Long id : ids) {
            Membro membro = membroRepository.findById(id)
                    .orElseThrow(() -> new NegocioException("Responsável deve ser um membro cadastrado"));
            resolvidos.add(new DepartamentoResponsavel(membro.getId(), membro.getNome()));
        }
        return resolvidos;
    }

    private void normalizar(Departamento departamento) {
        departamento.setNome(departamento.getNome().trim());
        if (departamento.getDescricao() != null) {
            String descricao = departamento.getDescricao().trim();
            departamento.setDescricao(descricao.isEmpty() ? null : descricao);
        }
    }

    private void validar(Departamento departamento, Long idAtual) {
        if (departamento.getNome() == null || departamento.getNome().isBlank()) {
            throw new NegocioException("Nome do departamento é obrigatório");
        }
        boolean semResponsavel = departamento.getResponsaveis() == null || departamento.getResponsaveis().isEmpty()
                || departamento.getResponsaveis().stream().allMatch(r -> r == null || r.id() == null);
        if (semResponsavel) {
            throw new NegocioException("Informe ao menos um responsável");
        }
        String nome = departamento.getNome().trim();
        boolean duplicado = repositoryPort.findAll().stream()
                .anyMatch(d -> nome.equalsIgnoreCase(d.getNome()) && !Objects.equals(d.getId(), idAtual));
        if (duplicado) {
            throw new NegocioException("Já existe um departamento cadastrado com este nome");
        }
    }
}
