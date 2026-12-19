package com.igreja.financeiro.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Departamento da igreja. Pode ter vários responsáveis; cada responsável precisa
 * ser um membro cadastrado na tabela de membros (qualquer cargo).
 */
public class Departamento {

    private Long id;
    private String nome;
    private List<DepartamentoResponsavel> responsaveis = new ArrayList<>();
    private TipoOferta tipoOferta;
    private String descricao;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Departamento() {
    }

    public Departamento(Long id, String nome, List<DepartamentoResponsavel> responsaveis,
                        TipoOferta tipoOferta, String descricao) {
        this.id = id;
        this.nome = nome;
        this.responsaveis = responsaveis == null ? new ArrayList<>() : new ArrayList<>(responsaveis);
        this.tipoOferta = tipoOferta;
        this.descricao = descricao;
    }

    public Departamento(Long id, String nome, List<DepartamentoResponsavel> responsaveis, String descricao) {
        this(id, nome, responsaveis, null, descricao);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public List<DepartamentoResponsavel> getResponsaveis() { return responsaveis; }
    public TipoOferta getTipoOferta() { return tipoOferta; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setResponsaveis(List<DepartamentoResponsavel> responsaveis) {
        this.responsaveis = responsaveis == null ? new ArrayList<>() : new ArrayList<>(responsaveis);
    }
    public void setTipoOferta(TipoOferta tipoOferta) { this.tipoOferta = tipoOferta; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
