import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { PlanejamentoService } from '../../core/planejamento.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  CATEGORIAS_DESPESA,
  CATEGORIAS_RECEITA_ORCAMENTO,
  CategoriaDespesa,
  CategoriaReceitaOrcamento,
  ItemPlanejamento,
  PlanejamentoOrcamento,
  TIPOS_ITEM_ORCAMENTO,
  TipoItemOrcamento,
  mensagemErro,
  rotuloCategoriaDespesa,
  rotuloCategoriaReceitaOrcamento,
} from '../../core/models';

@Component({
  selector: 'app-planejamento',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './planejamento.html',
})
export class PlanejamentoComponent implements OnInit {
  private readonly service = inject(PlanejamentoService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  planejamentos = signal<PlanejamentoOrcamento[]>([]);
  selecionado = signal<PlanejamentoOrcamento | null>(null);
  itens = signal<ItemPlanejamento[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoPlanejamentoId = signal<number | null>(null);
  editandoItemId = signal<number | null>(null);
  gerandoPdf = signal(false);

  readonly tipos = TIPOS_ITEM_ORCAMENTO;
  readonly categoriasReceita = CATEGORIAS_RECEITA_ORCAMENTO;
  readonly categoriasDespesa = CATEGORIAS_DESPESA;
  rotuloCategoriaDespesaFn = rotuloCategoriaDespesa;
  rotuloCategoriaReceita = rotuloCategoriaReceitaOrcamento;

  readonly form = this.fb.nonNullable.group({
    ano: [new Date().getFullYear(), [Validators.required, Validators.min(2000), Validators.max(2100)]],
    nome: ['', Validators.required],
    observacao: [''],
  });

  readonly itemForm = this.fb.nonNullable.group({
    tipo: ['RECEITA' as TipoItemOrcamento, Validators.required],
    categoriaReceita: ['DIZIMOS' as CategoriaReceitaOrcamento, Validators.required],
    categoriaDespesa: ['ENERGIA' as CategoriaDespesa, Validators.required],
    descricao: ['', Validators.required],
    valorPrevisto: [null as number | null, [Validators.required, Validators.min(0)]],
    valorRealizadoInformado: [null as number | null, [Validators.min(0)]],
    observacao: [''],
  });

  ngOnInit(): void {
    this.carregarPlanejamentos();
  }

  // ---- totais do planejamento selecionado ----
  private soma(tipo: TipoItemOrcamento, previsto: boolean): number {
    return this.itens()
      .filter((i) => i.tipo === tipo)
      .reduce((soma, i) => soma + Number(previsto ? i.valorPrevisto || 0 : i.valorRealizado || 0), 0);
  }

  previstoReceitas(): number { return this.soma('RECEITA', true); }
  realizadoReceitas(): number { return this.soma('RECEITA', false); }
  previstoDespesas(): number { return this.soma('DESPESA', true); }
  realizadoDespesas(): number { return this.soma('DESPESA', false); }
  saldoPrevisto(): number { return this.previstoReceitas() - this.previstoDespesas(); }
  saldoRealizado(): number { return this.realizadoReceitas() - this.realizadoDespesas(); }

  percentual(previsto: number, realizado: number): number {
    return previsto > 0 ? (realizado / previsto) * 100 : 0;
  }

  larguraExecucao(item: ItemPlanejamento): number {
    return Math.min(100, Math.max(0, Number(item.percentualExecucao || 0)));
  }

  rotuloCategoria(item: ItemPlanejamento): string {
    return item.tipo === 'DESPESA'
      ? rotuloCategoriaDespesa(item.categoriaDespesa as CategoriaDespesa)
      : rotuloCategoriaReceitaOrcamento(item.categoriaReceita);
  }

  // ---- planejamentos ----
  carregarPlanejamentos(selecionarPrimeiro = true): void {
    this.erro.set('');
    this.service.listar().subscribe({
      next: (lista) => {
        this.planejamentos.set(lista);
        const sel = this.selecionado();
        const atual = sel ? lista.find((p) => p.id === sel.id) ?? null : null;
        if (atual) {
          this.selecionado.set(atual);
          this.carregarItens(atual.id);
        } else if (selecionarPrimeiro && lista.length > 0) {
          this.selecionar(lista[0]);
        } else {
          this.selecionado.set(null);
          this.itens.set([]);
        }
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  salvarPlanejamento(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const v = this.form.getRawValue();
    const dados = { ano: v.ano, nome: v.nome, observacao: v.observacao || undefined };
    const id = this.editandoPlanejamentoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: (salvo) => {
        this.sucesso.set(id ? 'Planejamento atualizado.' : 'Planejamento criado.');
        this.cancelarPlanejamento();
        this.carregarPlanejamentos(false);
        this.selecionar(salvo);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editarPlanejamento(p: PlanejamentoOrcamento): void {
    this.editandoPlanejamentoId.set(p.id);
    this.sucesso.set('');
    this.form.setValue({ ano: p.ano, nome: p.nome, observacao: p.observacao ?? '' });
  }

  cancelarPlanejamento(): void {
    this.editandoPlanejamentoId.set(null);
    this.form.reset({ ano: new Date().getFullYear(), nome: '', observacao: '' });
  }

  excluirPlanejamento(p: PlanejamentoOrcamento): void {
    if (!confirm(`Excluir o planejamento "${p.nome}" (${p.ano})? Os itens também serão excluídos.`)) return;
    this.service.excluir(p.id).subscribe({
      next: () => {
        if (this.selecionado()?.id === p.id) {
          this.selecionado.set(null);
          this.itens.set([]);
        }
        this.sucesso.set('Planejamento excluído.');
        this.carregarPlanejamentos();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  selecionar(p: PlanejamentoOrcamento): void {
    this.selecionado.set(p);
    this.cancelarItem();
    this.carregarItens(p.id);
  }

  carregarItens(planejamentoId: number): void {
    this.service.listarItens(planejamentoId).subscribe({
      next: (lista) => this.itens.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  // ---- itens ----
  salvarItem(): void {
    const planejamento = this.selecionado();
    if (!planejamento || this.itemForm.invalid) {
      this.itemForm.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const v = this.itemForm.getRawValue();
    const dados = {
      tipo: v.tipo,
      categoriaReceita: v.tipo === 'RECEITA' ? v.categoriaReceita : null,
      categoriaDespesa: v.tipo === 'DESPESA' ? v.categoriaDespesa : null,
      descricao: v.descricao,
      valorPrevisto: v.valorPrevisto ?? 0,
      valorRealizadoInformado: v.valorRealizadoInformado,
      observacao: v.observacao || undefined,
    };
    const id = this.editandoItemId();
    const operacao = id
      ? this.service.atualizarItem(planejamento.id, id, dados)
      : this.service.cadastrarItem(planejamento.id, dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Item atualizado.' : 'Item adicionado ao planejamento.');
        this.cancelarItem();
        this.carregarItens(planejamento.id);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editarItem(item: ItemPlanejamento): void {
    const planejamento = this.selecionado();
    if (!planejamento) return;
    this.editandoItemId.set(item.id);
    this.sucesso.set('');
    this.itemForm.setValue({
      tipo: item.tipo,
      categoriaReceita: (item.categoriaReceita ?? 'DIZIMOS') as CategoriaReceitaOrcamento,
      categoriaDespesa: (item.categoriaDespesa ?? 'ENERGIA') as CategoriaDespesa,
      descricao: item.descricao,
      valorPrevisto: Number(item.valorPrevisto || 0),
      valorRealizadoInformado: item.valorRealizadoInformado === null || item.valorRealizadoInformado === undefined
        ? null : Number(item.valorRealizadoInformado),
      observacao: item.observacao ?? '',
    });
  }

  cancelarItem(): void {
    this.editandoItemId.set(null);
    this.itemForm.reset({ tipo: 'RECEITA', categoriaReceita: 'DIZIMOS', categoriaDespesa: 'ENERGIA' });
  }

  excluirItem(item: ItemPlanejamento): void {
    const planejamento = this.selecionado();
    if (!planejamento) return;
    if (!confirm(`Excluir o item "${item.descricao}" do planejamento?`)) return;
    this.service.excluirItem(planejamento.id, item.id).subscribe({
      next: () => {
        this.sucesso.set('Item excluído.');
        this.carregarItens(planejamento.id);
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  /** Gera e baixa o PDF do planejamento selecionado (previsto x realizado). */
  baixarRelatorioPdf(): void {
    const planejamento = this.selecionado();
    if (!planejamento) return;
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioPlanejamentoPdf(planejamento.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `relatorio-planejamento-orcamentario-${planejamento.ano}.pdf`;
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

  campoInvalido(form: typeof this.form | typeof this.itemForm, campo: string): boolean {
    const c = form.controls[campo as keyof typeof form.controls];
    return c.invalid && c.touched;
  }
}
