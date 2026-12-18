package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Recibo;
import com.igreja.financeiro.domain.port.out.ReciboRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReciboServiceTest {

    static class FakeRepo implements ReciboRepositoryPort {
        List<Recibo> dados = new ArrayList<>();
        private long proximoId = 1;
        public Recibo save(Recibo r) {
            if (r.getId() == null) r.setId(proximoId++);
            dados.add(r);
            return r;
        }
        public Optional<Recibo> findById(Long id) { return dados.stream().filter(r -> id.equals(r.getId())).findFirst(); }
        public List<Recibo> findAll() { return dados; }
        public void deleteById(Long id) { dados.removeIf(r -> id.equals(r.getId())); }
    }

    private Recibo reciboValido() {
        return new Recibo(null, new BigDecimal("150.00"), "cento e cinquenta reais",
                "Compra de material de limpeza", LocalDate.of(2026, 12, 15),
                "Maria Oliveira", "12.345.678-9", "529.982.247-25");
    }

    @Test
    void cadastraAtualizaListaEExclui() {
        var service = new ReciboService(new FakeRepo());

        Recibo salvo = service.cadastrar(reciboValido());
        assertNotNull(salvo.getId());
        assertEquals(1, service.listar().size());

        Recibo edicao = reciboValido();
        edicao.setValor(new BigDecimal("200.00"));
        edicao.setReferenteA("Reembolso de combustivel");
        Recibo atualizado = service.atualizar(salvo.getId(), edicao);
        assertEquals(new BigDecimal("200.00"), atualizado.getValor());
        assertEquals("Reembolso de combustivel", atualizado.getReferenteA());

        service.excluir(salvo.getId());
        assertEquals(0, service.listar().size());
        assertThrows(RuntimeException.class, () -> service.buscarPorId(salvo.getId()));
    }

    @Test
    void rejeitaValorInvalidoNomeVazioESemData() {
        var service = new ReciboService(new FakeRepo());

        Recibo semValor = reciboValido();
        semValor.setValor(BigDecimal.ZERO);
        assertThrows(NegocioException.class, () -> service.cadastrar(semValor));

        Recibo semNome = reciboValido();
        semNome.setNome("  ");
        assertThrows(NegocioException.class, () -> service.cadastrar(semNome));

        Recibo semData = reciboValido();
        semData.setData(null);
        assertThrows(NegocioException.class, () -> service.cadastrar(semData));
    }
}
