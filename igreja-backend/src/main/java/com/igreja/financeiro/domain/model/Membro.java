package com.igreja.financeiro.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Membro {

    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private String telefone;
    private LocalDate dataNascimento;
    private LocalDate dataCasamento;
    private CargoMembro cargo = CargoMembro.MEMBRO;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Membro() {
    }

    public Membro(Long id, String nome, String email, String cpf, String telefone) {
        this(id, nome, email, cpf, telefone, null, null);
    }

    public Membro(Long id, String nome, String email, String cpf, String telefone,
                  LocalDate dataNascimento, LocalDateTime criadoEm) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.telefone = telefone;
        this.dataNascimento = dataNascimento;
        if (criadoEm != null) {
            this.criadoEm = criadoEm;
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getCpf() { return cpf; }
    public String getTelefone() { return telefone; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public LocalDate getDataCasamento() { return dataCasamento; }
    public CargoMembro getCargo() { return cargo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public void setId(Long id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setEmail(String email) { this.email = email; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public void setDataCasamento(LocalDate dataCasamento) { this.dataCasamento = dataCasamento; }
    public void setCargo(CargoMembro cargo) { this.cargo = cargo; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
