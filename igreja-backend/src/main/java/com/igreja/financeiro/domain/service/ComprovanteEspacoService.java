package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.EspacoComprovantes;
import com.igreja.financeiro.domain.port.in.ComprovanteEspacoUseCase;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;

public class ComprovanteEspacoService implements ComprovanteEspacoUseCase {

    private final ArmazenamentoComprovantePort armazenamento;

    public ComprovanteEspacoService(ArmazenamentoComprovantePort armazenamento) {
        this.armazenamento = armazenamento;
    }

    @Override
    public EspacoComprovantes consultar() {
        return armazenamento.espaco();
    }
}
