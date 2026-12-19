package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.*;

import com.igreja.financeiro.domain.model.TipoOferta;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departamentos")
public class DepartamentoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String nome;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "departamento_responsaveis",
            joinColumns = @JoinColumn(name = "departamento_id"),
            inverseJoinColumns = @JoinColumn(name = "membro_id"))
    private List<MembroJpaEntity> responsaveis = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private TipoOferta tipoOferta;

    @Column(length = 500)
    private String descricao;

    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public List<MembroJpaEntity> getResponsaveis() { return responsaveis; }
    public void setResponsaveis(List<MembroJpaEntity> responsaveis) { this.responsaveis = responsaveis; }
    public TipoOferta getTipoOferta() { return tipoOferta; }
    public void setTipoOferta(TipoOferta tipoOferta) { this.tipoOferta = tipoOferta; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
