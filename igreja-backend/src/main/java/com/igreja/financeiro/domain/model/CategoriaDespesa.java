package com.igreja.financeiro.domain.model;

public enum CategoriaDespesa {
    ENERGIA("Energia"),
    AGUA("Água"),
    ALUGUEL("Aluguel"),
    MANUTENCAO_PREDIAL("Manutenção Predial"),
    MATERIAIS("Materiais"),
    SALARIO_ENCARGOS("Salário e Encargos"),
    ASSISTENCIA_SOCIAL("Assistência Social"),
    DIVULGACAO("Divulgação"),
    COMBUSTIVEL("Combustível"),
    LIMPEZA_TEMPLO("Limpeza Templo"),
    MONITORAMENTO_SEGURANCA("Monitoramento e Segurança"),
    AJUDA_DE_CUSTO("Ajuda de Custo"),
    ALIMENTACAO("Alimentação"),
    OUTRAS("Outras");

    private final String descricao;

    CategoriaDespesa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
