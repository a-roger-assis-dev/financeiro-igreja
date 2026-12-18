package com.igreja.financeiro.domain.model;

public enum CategoriaPatrimonio {
    MOBILIARIO("Mobiliário"),
    EQUIPAMENTOS("Equipamentos"),
    AUDIO_VIDEO("Áudio e Vídeo"),
    INSTRUMENTOS_MUSICAIS("Instrumentos Musicais"),
    INFORMATICA("Informática"),
    COZINHA("Cozinha"),
    VEICULO("Veículo"),
    IMOVEL("Imóvel"),
    RESERVAS("Reservas"),
    INVESTIMENTOS("Investimentos"),
    OUTROS("Outros");

    private final String descricao;

    CategoriaPatrimonio(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
