package com.igreja.financeiro.domain.port.in;

import com.igreja.financeiro.domain.model.UsuarioAutenticado;

import java.util.List;

public interface AutenticacaoUseCase {

    /** Login por e-mail (do cadastro do membro) + senha; só Pastor/Tesoureiro entram. */
    UsuarioAutenticado autenticar(String email, String senha);

    /** Usuários autorizados (todos os membros Pastor/Tesoureiro, com acesso garantido), por nome. */
    List<UsuarioAutenticado> listarAutorizados();

    /** O próprio usuário troca a senha informando a atual. */
    UsuarioAutenticado trocarSenhaPropria(Long membroId, String senhaAtual, String novaSenha);

    /** Pastor/Tesoureiro redefine a senha de outro autorizado (fluxo "esqueci a senha"): vira temporária. */
    UsuarioAutenticado redefinirSenha(Long solicitanteMembroId, Long membroIdAlvo, String novaSenha);

    /** Garante acessos dos autorizados atuais; se nenhum existir, cria o pastor e o tesoureiro padrão. */
    void garantirAcessosAutorizados();
}
