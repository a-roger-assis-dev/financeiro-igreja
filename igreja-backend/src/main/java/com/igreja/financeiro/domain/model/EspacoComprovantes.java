package com.igreja.financeiro.domain.model;

/** Espaço ocupado pelos comprovantes e situação do disco onde ficam armazenados. */
public record EspacoComprovantes(long arquivosBytes, long arquivosQuantidade, long discoTotalBytes, long discoLivreBytes) {

    public double usoPercentual() {
        if (discoTotalBytes <= 0) {
            return 0;
        }
        double usado = (double) (discoTotalBytes - discoLivreBytes) / discoTotalBytes * 100.0;
        return Math.max(0, Math.min(100, usado));
    }
}
