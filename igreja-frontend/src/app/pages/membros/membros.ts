import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MembroService } from '../../core/membro.service';
import { RelatorioService } from '../../core/relatorio.service';
import { ConfiguracaoService } from '../../core/configuracao.service';
import {
  CARGOS_MEMBRO,
  CargoMembro,
  Membro,
  mensagemErro,
  rotuloCargoMembro,
} from '../../core/models';

@Component({
  selector: 'app-membros',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './membros.html',
})
export class MembrosComponent implements OnInit {
  private readonly service = inject(MembroService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly configuracaoService = inject(ConfiguracaoService);
  private readonly fb = inject(FormBuilder);

  /** Configuração global: exibe ou oculta todos os aniversários no dashboard. */
  exibirAniversariosDashboard = signal(true);
  gerandoPdf = signal(false);
  membros = signal<Membro[]>([]);
  /** Paginação: 10 membros por página (pagina 0-based, como na API). */
  readonly tamanhoPagina = 10;
  paginaAtual = signal(0);
  totalPaginas = signal(0);
  totalElementos = signal(0);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  buscando = '';

  readonly cargos = CARGOS_MEMBRO;
  rotuloCargo = rotuloCargoMembro;

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.pattern(/^\s*\S+(?:\s+\S+)+\s*$/)]],
    email: [{ value: '', disabled: true }], // sempre desabilitado (cadastro e edição)
    cpf: [{ value: '', disabled: true }], // sempre desabilitado (cadastro e edição)
    telefone: [{ value: '', disabled: true }], // sempre desabilitado (cadastro e edição)
    dataNascimento: [''], // opcional: aniversário pode não ser informado
    dataCasamento: [''], // opcional: membro pode não ser casado
    cargo: ['MEMBRO' as CargoMembro, Validators.required],
  });

  ngOnInit(): void {
    this.carregar();
    this.carregarConfiguracaoAniversarios();
  }

  carregarConfiguracaoAniversarios(): void {
    this.configuracaoService.obterAniversariosDashboard().subscribe({
      next: (cfg) => this.exibirAniversariosDashboard.set(cfg.exibirAniversariosDashboard),
      error: () => this.exibirAniversariosDashboard.set(true),
    });
  }

  alternarExibicaoAniversarios(valor: boolean): void {
    this.erro.set('');
    this.exibirAniversariosDashboard.set(valor);
    this.configuracaoService.atualizarAniversariosDashboard(valor).subscribe({
      next: (cfg) => this.exibirAniversariosDashboard.set(cfg.exibirAniversariosDashboard),
      error: (err) => {
        this.exibirAniversariosDashboard.set(!valor);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  carregar(pagina: number = this.paginaAtual()): void {
    this.erro.set('');
    this.service.listarPaginado(this.buscando || undefined, pagina, this.tamanhoPagina).subscribe({
      next: (res) => {
        this.membros.set(res.conteudo);
        this.paginaAtual.set(res.pagina);
        this.totalPaginas.set(res.totalPaginas);
        this.totalElementos.set(res.totalElementos);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  buscar(): void {
    this.paginaAtual.set(0);
    this.carregar(0);
  }

  irParaPagina(pagina: number): void {
    if (pagina < 0 || (this.totalPaginas() > 0 && pagina >= this.totalPaginas())) {
      return;
    }
    this.paginaAtual.set(pagina);
    this.carregar(pagina);
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const bruto = this.form.getRawValue();
    const dados = {
      ...bruto,
      dataNascimento: bruto.dataNascimento || null,
      dataCasamento: bruto.dataCasamento || null,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Membro atualizado com sucesso.' : 'Membro cadastrado com sucesso.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(membro: Membro): void {
    this.editandoId.set(membro.id);
    this.sucesso.set('');
    this.form.setValue({
      nome: membro.nome,
      email: membro.email,
      cpf: membro.cpf,
      telefone: membro.telefone ?? '',
      dataNascimento: membro.dataNascimento ? membro.dataNascimento.substring(0, 10) : '',
      dataCasamento: membro.dataCasamento ? membro.dataCasamento.substring(0, 10) : '',
      cargo: membro.cargo ?? 'MEMBRO',
    });
    // E-mail, CPF e telefone permanecem desabilitados (sempre não editáveis pelo formulário)
    this.form.controls.email.disable();
    this.form.controls.cpf.disable();
    this.form.controls.telefone.disable();
    this.rolarParaTopo();
  }

  /** Leva o usuário ao topo da página para ver o formulário de edição. */
  private rolarParaTopo(): void {
    const suave = !window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    window.scrollTo({ top: 0, behavior: suave ? 'smooth' : 'auto' });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ cargo: 'MEMBRO' });
  }

  excluir(membro: Membro): void {
    if (!confirm(`Excluir o membro "${membro.nome}"? Dízimos/ofertas vinculados impedirão a exclusão.`)) {
      return;
    }
    this.service.excluir(membro.id).subscribe({
      next: () => {
        this.sucesso.set('Membro excluído.');
        // Se era o único item da página (e não é a primeira), volta uma página.
        const eraUltimoDaPagina = this.membros().length === 1 && this.paginaAtual() > 0;
        this.carregar(eraUltimoDaPagina ? this.paginaAtual() - 1 : this.paginaAtual());
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  idadeAnos(dataNascimento?: string | null): number | null {
    if (!dataNascimento) return null;
    const nasc = new Date(`${dataNascimento.substring(0, 10)}T00:00:00`);
    if (isNaN(nasc.getTime())) return null;
    const hoje = new Date();
    let idade = hoje.getFullYear() - nasc.getFullYear();
    const antesDoAniversario =
      hoje.getMonth() < nasc.getMonth() ||
      (hoje.getMonth() === nasc.getMonth() && hoje.getDate() < nasc.getDate());
    if (antesDoAniversario) idade--;
    return idade;
  }

  aniversarioEsteMes(dataNascimento?: string | null): boolean {
    if (!dataNascimento) return false;
    const nasc = new Date(`${dataNascimento.substring(0, 10)}T00:00:00`);
    return !isNaN(nasc.getTime()) && nasc.getMonth() === new Date().getMonth();
  }

  /** Gera e baixa o PDF com a relação de membros (logo + Assembleia de Deus PSV). */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioMembrosPdf().subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'relatorio-membros.pdf';
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoPdf.set(false);
      },
      error: (err) => {
        this.gerandoPdf.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  campoInvalido(campo: string): boolean {
    const c = this.form.controls[campo as keyof typeof this.form.controls];
    return c.invalid && c.touched;
  }
}
