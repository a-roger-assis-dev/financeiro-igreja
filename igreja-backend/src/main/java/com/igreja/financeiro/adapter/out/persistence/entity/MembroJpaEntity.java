package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.*;

import com.igreja.financeiro.domain.model.CargoMembro;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "membros")
public class MembroJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(length = 20)
    private String telefone;

    private LocalDate dataNascimento;

    private LocalDate dataCasamento;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private CargoMembro cargo;

    private LocalDateTime criadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public LocalDate getDataCasamento() { return dataCasamento; }
    public void setDataCasamento(LocalDate dataCasamento) { this.dataCasamento = dataCasamento; }
    public CargoMembro getCargo() { return cargo; }
    public void setCargo(CargoMembro cargo) { this.cargo = cargo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
