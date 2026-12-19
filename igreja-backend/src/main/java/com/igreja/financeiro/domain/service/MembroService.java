package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Pagina;
import com.igreja.financeiro.domain.port.in.MembroUseCase;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.util.CpfValidator;

import java.time.LocalDate;
import java.util.List;

public class MembroService implements MembroUseCase {

    private final MembroRepositoryPort repositoryPort;

    public MembroService(MembroRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Membro cadastrar(Membro membro) {
        validar(membro, null);
        membro.setId(null);
        String cpfDigitos = CpfValidator.apenasDigitos(membro.getCpf());
        membro.setCpf(cpfDigitos.isEmpty() ? null : cpfDigitos);
        membro.setEmail(membro.getEmail() == null || membro.getEmail().isBlank() ? null : membro.getEmail().trim());
        return repositoryPort.save(membro);
    }

    @Override
    public Membro atualizar(Long id, Membro membro) {
        Membro existente = buscarPorId(id);
        validar(membro, id);
        existente.setNome(membro.getNome());
        // E-mail, CPF e telefone não são editáveis após o cadastro: mantêm os valores originais
        existente.setDataNascimento(membro.getDataNascimento());
        existente.setDataCasamento(membro.getDataCasamento());
        existente.setCargo(membro.getCargo() == null ? CargoMembro.MEMBRO : membro.getCargo());
        return repositoryPort.save(existente);
    }

    @Override
    public void excluir(Long id) {
        buscarPorId(id);
        repositoryPort.deleteById(id);
    }

    @Override
    public Membro buscarPorId(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Membro", id));
    }

    @Override
    public List<Membro> listar(String busca) {
        return repositoryPort.findAll(busca);
    }

    @Override
    public Pagina<Membro> listarPaginado(String busca, int pagina, int tamanho) {
        if (pagina < 0) {
            throw new NegocioException("Número da página não pode ser negativo");
        }
        if (tamanho <= 0) {
            throw new NegocioException("Tamanho da página deve ser positivo");
        }
        List<Membro> todos = listar(busca);
        long total = todos.size();
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamanho);
        // Página além do fim (ex.: após exclusão do último item) volta para a última válida.
        int paginaEfetiva = totalPaginas == 0 ? 0 : Math.min(pagina, totalPaginas - 1);
        int inicio = Math.min(paginaEfetiva * tamanho, todos.size());
        int fim = Math.min(inicio + tamanho, todos.size());
        return new Pagina<>(todos.subList(inicio, fim), paginaEfetiva, tamanho, total, totalPaginas);
    }

    private void validar(Membro membro, Long idAtual) {
        if (membro.getNome() == null || membro.getNome().isBlank()) {
            throw new NegocioException("Nome do membro é obrigatório");
        }
        // Nome deve conter ao menos nome e um sobrenome (duas palavras)
        if (membro.getNome().trim().split("\\s+").length < 2) {
            throw new NegocioException("Informe ao menos nome e sobrenome");
        }
        // E-mail é opcional (campo desabilitado no formulário); quando informado, precisa ser válido
        if (membro.getEmail() != null && !membro.getEmail().isBlank()
                && !membro.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new NegocioException("E-mail inválido");
        }
        // CPF é opcional na inserção; quando informado, precisa ser válido
        String cpfDigitos = CpfValidator.apenasDigitos(membro.getCpf());
        if (!cpfDigitos.isEmpty() && !CpfValidator.isValido(cpfDigitos)) {
            throw new NegocioException("CPF inválido");
        }
        // Data de nascimento é opcional; quando informada, não pode ser futura.
        if (membro.getDataNascimento() != null && membro.getDataNascimento().isAfter(LocalDate.now())) {
            throw new NegocioException("Data de nascimento não pode ser futura");
        }
        // Data de casamento é opcional (membro pode não ser casado); quando informada, não pode ser futura.
        if (membro.getDataCasamento() != null && membro.getDataCasamento().isAfter(LocalDate.now())) {
            throw new NegocioException("Data de casamento não pode ser futura");
        }
        if (membro.getCargo() == null) {
            membro.setCargo(CargoMembro.MEMBRO);
        }
        String cpf = CpfValidator.apenasDigitos(membro.getCpf());
        if (!cpf.isEmpty() && repositoryPort.existsByCpf(cpf) && !mesmoRegistro(cpf, idAtual, true)) {
            throw new NegocioException("Já existe um membro cadastrado com este CPF");
        }
        if (membro.getEmail() != null && !membro.getEmail().isBlank()
                && repositoryPort.existsByEmail(membro.getEmail()) && !mesmoRegistro(membro.getEmail(), idAtual, false)) {
            throw new NegocioException("Já existe um membro cadastrado com este e-mail");
        }
    }

    private boolean mesmoRegistro(String valor, Long idAtual, boolean porCpf) {
        if (idAtual == null) {
            return false;
        }
        return repositoryPort.findById(idAtual)
                .map(m -> porCpf ? valor.equals(CpfValidator.apenasDigitos(m.getCpf()))
                        : valor.equalsIgnoreCase(m.getEmail()))
                .orElse(false);
    }
}
