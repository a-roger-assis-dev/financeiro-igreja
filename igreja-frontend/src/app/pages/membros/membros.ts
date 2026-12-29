import { Component, ElementRef, OnDestroy, OnInit, ViewChild, inject, signal } from '@angular/core';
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
export class MembrosComponent implements OnInit, OnDestroy {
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
  /** Sugestões do autocomplete de busca. */
  sugestoes = signal<Membro[]>([]);
  sugestoesAbertas = signal(false);
  indiceSugestao = signal(-1);
  private timerBusca: ReturnType<typeof setTimeout> | null = null;
  private buscaSeq = 0;
  @ViewChild('buscaInput') buscaInput?: ElementRef<HTMLInputElement>;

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

  ngOnDestroy(): void {
    this.cancelarTimerBusca();
  }

  private cancelarTimerBusca(): void {
    if (this.timerBusca) {
      clearTimeout(this.timerBusca);
      this.timerBusca = null;
    }
  }

  carregar(pagina: number = this.paginaAtual()): void {
    this.consultar(this.buscando.trim(), pagina, false);
  }

  private consultar(termo: string, pagina: number, comSugestoes: boolean): void {
    const seq = ++this.buscaSeq;
    this.erro.set('');
    this.service.listarPaginado(termo || undefined, pagina, this.tamanhoPagina).subscribe({
      next: (res) => {
        if (seq !== this.buscaSeq) return;
        this.membros.set(res.conteudo);
        this.paginaAtual.set(res.pagina);
        this.totalPaginas.set(res.totalPaginas);
        this.totalElementos.set(res.totalElementos);
        if (comSugestoes) {
          this.sugestoes.set(res.conteudo.slice(0, 6));
          this.sugestoesAbertas.set(true);
          this.indiceSugestao.set(-1);
        } else {
          this.sugestoesAbertas.set(false);
          this.indiceSugestao.set(-1);
        }
      },
      error: (err) => {
        if (seq !== this.buscaSeq) return;
        this.erro.set(mensagemErro(err));
      },
    });
  }

  /** Digitou na busca: filtra a tabela e abre sugestões após uma breve pausa. */
  aoDigitar(valor: string): void {
    this.buscando = valor;
    this.indiceSugestao.set(-1);
    this.cancelarTimerBusca();
    const termo = valor.trim();
    if (!termo) {
      this.sugestoes.set([]);
      this.sugestoesAbertas.set(false);
    }
    this.timerBusca = setTimeout(() => {
      this.timerBusca = null;
      this.consultar(termo, 0, termo.length > 0);
    }, 250);
  }

  aoFocar(): void {
    if (this.buscando.trim() && this.sugestoes().length > 0) {
      this.sugestoesAbertas.set(true);
    }
  }

  aoSairDoCampo(event: FocusEvent): void {
    const atual = event.currentTarget as HTMLElement | null;
    const destino = event.relatedTarget as Node | null;
    if (!atual || !destino || !atual.contains(destino)) {
      this.sugestoesAbertas.set(false);
      this.indiceSugestao.set(-1);
    }
  }

  aoTeclarBusca(event: KeyboardEvent): void {
    const sugestoes = this.sugestoes();
    const aberto = this.sugestoesAbertas();
    if (event.key === 'ArrowDown') {
      event.preventDefault();
      if (!aberto && this.buscando.trim()) {
        this.sugestoesAbertas.set(true);
      }
      if (sugestoes.length > 0) {
        this.indiceSugestao.update((i) => (i + 1) % sugestoes.length);
      }
    } else if (event.key === 'ArrowUp') {
      event.preventDefault();
      if (sugestoes.length > 0) {
        this.indiceSugestao.update((i) => (i - 1 + sugestoes.length) % sugestoes.length);
      }
    } else if (event.key === 'Enter') {
      event.preventDefault();
      const indice = this.indiceSugestao();
      if (aberto && indice >= 0 && sugestoes[indice]) {
        this.selecionarSugestao(sugestoes[indice]);
      } else {
        this.buscar();
      }
    } else if (event.key === 'Escape') {
      this.sugestoesAbertas.set(false);
      this.indiceSugestao.set(-1);
    }
  }

  selecionarSugestao(membro: Membro): void {
    this.cancelarTimerBusca();
    this.buscando = membro.nome;
    this.sugestoesAbertas.set(false);
    this.indiceSugestao.set(-1);
    this.paginaAtual.set(0);
    this.consultar(membro.nome, 0, false);
  }

  limparBusca(): void {
    this.cancelarTimerBusca();
    this.buscando = '';
    this.sugestoes.set([]);
    this.sugestoesAbertas.set(false);
    this.indiceSugestao.set(-1);
    this.paginaAtual.set(0);
    this.consultar('', 0, false);
    this.buscaInput?.nativeElement.focus();
  }

  buscar(): void {
    this.cancelarTimerBusca();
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
