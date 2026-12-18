package com.igreja.financeiro.domain.model;

import java.time.LocalDateTime;

/** Acesso ao sistema de um membro autorizado (Pastor ou Tesoureiro): login = e-mail do cadastro. */
public class UsuarioAcesso {

    private Long id;
    private Long membroId;
    private String email;
    private String senhaHash;
    private boolean trocarSenhaObrigatorio;
    /** Tentativas de login com senha errada desde a última acerto (proteção contra força bruta). */
    private int tentativasInvalidas;
    /** Quando o bloqueio temporário da conta expira; null = conta liberada. */
    private LocalDateTime bloqueadoAte;

    public UsuarioAcesso() {
    }

    public UsuarioAcesso(Long id, Long membroId, String email, String senhaHash, boolean trocarSenhaObrigatorio) {
        this.id = id;
        this.membroId = membroId;
        this.email = email;
        this.senhaHash = senhaHash;
        this.trocarSenhaObrigatorio = trocarSenhaObrigatorio;
    }

    public Long getId() { return id; }
    public Long getMembroId() { return membroId; }
    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
    public boolean isTrocarSenhaObrigatorio() { return trocarSenhaObrigatorio; }
    public int getTentativasInvalidas() { return tentativasInvalidas; }
    public LocalDateTime getBloqueadoAte() { return bloqueadoAte; }

    public void setId(Long id) { this.id = id; }
    public void setMembroId(Long membroId) { this.membroId = membroId; }
    public void setEmail(String email) { this.email = email; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public void setTrocarSenhaObrigatorio(boolean trocarSenhaObrigatorio) {
        this.trocarSenhaObrigatorio = trocarSenhaObrigatorio;
    }
    public void setTentativasInvalidas(int tentativasInvalidas) { this.tentativasInvalidas = tentativasInvalidas; }
    public void setBloqueadoAte(LocalDateTime bloqueadoAte) { this.bloqueadoAte = bloqueadoAte; }

    /** true quando a conta ainda está no período de bloqueio. */
    public boolean estaBloqueado(LocalDateTime agora) {
        return bloqueadoAte != null && bloqueadoAte.isAfter(agora);
    }

    /** Registra uma tentativa de login com senha errada; ao atingir o limite, bloqueia até o horário indicado. */
    public void registrarTentativaInvalida(int limite, LocalDateTime momentoBloqueio) {
        tentativasInvalidas++;
        if (tentativasInvalidas >= limite) {
            bloqueadoAte = momentoBloqueio;
        }
    }

    /** Zera o contador e o bloqueio (login correto ou redefinição de senha por outro responsável). */
    public void limparBloqueio() {
        tentativasInvalidas = 0;
        bloqueadoAte = null;
    }
}
