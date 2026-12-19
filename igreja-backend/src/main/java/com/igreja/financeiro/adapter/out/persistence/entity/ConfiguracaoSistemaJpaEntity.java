package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Linha única (id = 1) com as configurações globais do sistema. */
@Entity
@Table(name = "configuracao_sistema")
public class ConfiguracaoSistemaJpaEntity {

    @Id
    private Long id = 1L;

    @Column(name = "exibir_aniversarios_dashboard", nullable = false)
    private Boolean exibirAniversariosDashboard = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Boolean getExibirAniversariosDashboard() { return exibirAniversariosDashboard; }
    public void setExibirAniversariosDashboard(Boolean exibirAniversariosDashboard) {
        this.exibirAniversariosDashboard = exibirAniversariosDashboard;
    }
}
