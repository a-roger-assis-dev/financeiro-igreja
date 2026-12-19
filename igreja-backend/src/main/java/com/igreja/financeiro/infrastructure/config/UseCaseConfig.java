package com.igreja.financeiro.infrastructure.config;

import com.igreja.financeiro.domain.port.in.*;
import com.igreja.financeiro.domain.port.out.*;
import com.igreja.financeiro.domain.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root: liga as portas de entrada (in) aos servicos de dominio. */
@Configuration
public class UseCaseConfig {

    @Bean
    public MembroUseCase membroUseCase(MembroRepositoryPort membroRepository) {
        return new MembroService(membroRepository);
    }

    @Bean
    public ComprovanteEspacoUseCase comprovanteEspacoUseCase(ArmazenamentoComprovantePort comprovantes) {
        return new ComprovanteEspacoService(comprovantes);
    }

    @Bean
    public AuditoriaService auditoriaService(HistoricoAlteracaoRepositoryPort historico,
                                             UsuarioAtualPort usuarioAtual,
                                             MembroRepositoryPort membroRepository) {
        return new AuditoriaService(historico, usuarioAtual, membroRepository);
    }

    @Bean
    public HistoricoUseCase historicoUseCase(HistoricoAlteracaoRepositoryPort historico) {
        return new HistoricoService(historico);
    }

    @Bean
    public DizimoUseCase dizimoUseCase(DizimoRepositoryPort dizimoRepository, MembroRepositoryPort membroRepository,
                                       ArmazenamentoComprovantePort comprovantes,
                                       FechamentoRepositoryPort fechamentoRepository,
                                       AuditoriaService auditoria) {
        return new DizimoService(dizimoRepository, membroRepository, comprovantes, fechamentoRepository, auditoria);
    }

    @Bean
    public OfertaUseCase ofertaUseCase(OfertaRepositoryPort ofertaRepository, MembroRepositoryPort membroRepository,
                                       CampanhaRepositoryPort campanhaRepository,
                                       ArmazenamentoComprovantePort comprovantes,
                                       FechamentoRepositoryPort fechamentoRepository,
                                       AuditoriaService auditoria) {
        return new OfertaService(ofertaRepository, membroRepository, campanhaRepository, comprovantes,
                fechamentoRepository, auditoria);
    }

    @Bean
    public DepartamentoUseCase departamentoUseCase(DepartamentoRepositoryPort departamentoRepository,
                                                   MembroRepositoryPort membroRepository) {
        return new DepartamentoService(departamentoRepository, membroRepository);
    }

    @Bean
    public ConfiguracaoSistemaUseCase configuracaoSistemaUseCase(
            ConfiguracaoSistemaRepositoryPort configuracaoSistemaRepository) {
        return new ConfiguracaoSistemaService(configuracaoSistemaRepository);
    }

    @Bean
    public CampanhaUseCase campanhaUseCase(CampanhaRepositoryPort campanhaRepository,
                                           OfertaRepositoryPort ofertaRepository) {
        return new CampanhaService(campanhaRepository, ofertaRepository);
    }

    @Bean
    public DespesaUseCase despesaUseCase(DespesaRepositoryPort despesaRepository,
                                       MembroRepositoryPort membroRepository,
                                       ReciboRepositoryPort reciboRepository,
                                       FechamentoRepositoryPort fechamentoRepository,
                                       AuditoriaService auditoria) {
        return new DespesaService(despesaRepository, membroRepository, reciboRepository, fechamentoRepository,
                auditoria);
    }

    @Bean
    public PatrimonioUseCase patrimonioUseCase(PatrimonioRepositoryPort patrimonioRepository) {
        return new PatrimonioService(patrimonioRepository);
    }

    @Bean
    public ReservaInvestimentoUseCase reservaInvestimentoUseCase(ReservaInvestimentoRepositoryPort contaRepository,
                                                                   MovimentacaoReservaRepositoryPort movimentacaoRepository,
                                                                   FechamentoRepositoryPort fechamentoRepository) {
        return new ReservaInvestimentoService(contaRepository, movimentacaoRepository, fechamentoRepository);
    }

    @Bean
    public PlanejamentoUseCase planejamentoUseCase(PlanejamentoOrcamentoRepositoryPort planejamentoRepository,
                                                   ItemPlanejamentoRepositoryPort itemRepository,
                                                   DizimoRepositoryPort dizimoRepository,
                                                   OfertaRepositoryPort ofertaRepository,
                                                   DespesaRepositoryPort despesaRepository) {
        return new PlanejamentoService(planejamentoRepository, itemRepository,
                dizimoRepository, ofertaRepository, despesaRepository);
    }

    @Bean
    public RelatorioUseCase relatorioUseCase(DizimoRepositoryPort dizimoRepository,
                                             OfertaRepositoryPort ofertaRepository,
                                             MembroRepositoryPort membroRepository,
                                             DespesaRepositoryPort despesaRepository,
                                             CampanhaRepositoryPort campanhaRepository) {
        return new RelatorioService(dizimoRepository, ofertaRepository, membroRepository, despesaRepository, campanhaRepository);
    }

    @Bean
    public FechamentoUseCase fechamentoUseCase(FechamentoRepositoryPort fechamentoRepository,
                                               MembroRepositoryPort membroRepository) {
        return new FechamentoService(fechamentoRepository, membroRepository);
    }

    @Bean
    public ReciboUseCase reciboUseCase(ReciboRepositoryPort reciboRepository,
                                       FechamentoRepositoryPort fechamentoRepository) {
        return new ReciboService(reciboRepository, fechamentoRepository);
    }

    @Bean
    public AutenticacaoUseCase autenticacaoUseCase(MembroRepositoryPort membroRepository,
                                                   UsuarioAcessoRepositoryPort usuarioRepository,
                                                   CodificadorSenhaPort codificadorSenha) {
        return new AutenticacaoService(membroRepository, usuarioRepository, codificadorSenha);
    }

    @Bean
    public ResumoFinanceiroUseCase resumoFinanceiroUseCase(DizimoRepositoryPort dizimoRepository,
                                                             OfertaRepositoryPort ofertaRepository,
                                                             DespesaRepositoryPort despesaRepository,
                                                             MembroRepositoryPort membroRepository) {
        return new ResumoFinanceiroService(dizimoRepository, ofertaRepository, despesaRepository, membroRepository);
    }

    @Bean
    public DemonstrativoFechamentoUseCase demonstrativoFechamentoUseCase(
            ResumoFinanceiroUseCase resumoFinanceiroUseCase,
            ReservaInvestimentoUseCase reservaInvestimentoUseCase) {
        return new DemonstrativoFechamentoService(resumoFinanceiroUseCase, reservaInvestimentoUseCase);
    }
}
