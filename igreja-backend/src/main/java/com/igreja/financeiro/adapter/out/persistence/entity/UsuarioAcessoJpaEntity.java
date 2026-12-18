package com.igreja.financeiro.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios_acesso")
public class UsuarioAcessoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long membroId;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false)
    private boolean trocarSenhaObrigatorio;

    /** Tentativas de login com senha errada desde o último acerto (força bruta). */
    @Column(nullable = false)
    private int tentativasInvalidas;

    /** Fim do bloqueio temporário da conta; null = liberada. */
    private LocalDateTime bloqueadoAte;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMembroId() { return membroId; }
    public void setMembroId(Long membroId) { this.membroId = membroId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public boolean isTrocarSenhaObrigatorio() { return trocarSenhaObrigatorio; }
    public void setTrocarSenhaObrigatorio(boolean trocarSenhaObrigatorio) {
        this.trocarSenhaObrigatorio = trocarSenhaObrigatorio;
    }
    public int getTentativasInvalidas() { return tentativasInvalidas; }
    public void setTentativasInvalidas(int tentativasInvalidas) { this.tentativasInvalidas = tentativasInvalidas; }
    public LocalDateTime getBloqueadoAte() { return bloqueadoAte; }
    public void setBloqueadoAte(LocalDateTime bloqueadoAte) { this.bloqueadoAte = bloqueadoAte; }
}
