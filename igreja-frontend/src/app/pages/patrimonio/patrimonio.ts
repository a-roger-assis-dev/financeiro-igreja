import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { PatrimonioService } from '../../core/patrimonio.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  CATEGORIAS_PATRIMONIO,
  CategoriaPatrimonio,
  Patrimonio,
  SITUACOES_PATRIMONIO,
  SituacaoPatrimonio,
  mensagemErro,
  rotuloCategoriaPatrimonio,
  rotuloSituacaoPatrimonio,
} from '../../core/models';

@Component({
  selector: 'app-patrimonio',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './patrimonio.html',
})
export class PatrimonioComponent implements OnInit {
  private readonly service = inject(PatrimonioService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  bens = signal<Patrimonio[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  gerandoPdf = signal(false);

  filtroBusca = '';
  filtroCategoria = '' as '' | CategoriaPatrimonio;
  filtroSituacao = '' as '' | SituacaoPatrimonio;

  readonly categorias = CATEGORIAS_PATRIMONIO;
  readonly situacoes = SITUACOES_PATRIMONIO;
  rotuloCategoria = rotuloCategoriaPatrimonio;
  rotuloSituacao = rotuloSituacaoPatrimonio;

  readonly form = this.fb.nonNullable.group({
    descricao: ['', Validators.required],
    categoria: ['MOBILIARIO' as CategoriaPatrimonio, Validators.required],
    quantidade: [1, [Validators.required, Validators.min(1)]],
    valorUnitario: [null as number | null, [Validators.required, Validators.min(0)]],
    dataAquisicao: [''],
    situacao: ['BOM' as SituacaoPatrimonio, Validators.required],
    localizacao: [''],
    responsavel: [''],
    numeroPatrimonio: [''],
    observacao: [''],
  });

  ngOnInit(): void {
    this.carregar();
  }

  totalItens(): number {
    return this.bens().reduce((soma, b) => soma + Number(b.quantidade || 0), 0);
  }

  totalValor(): number {
    return this.bens().reduce((soma, b) => soma + this.valorTotal(b), 0);
  }

  valorTotal(bem: Patrimonio): number {
    if (bem.valorTotal !== undefined && bem.valorTotal !== null) return Number(bem.valorTotal);
    return Number(bem.quantidade || 0) * Number(bem.valorUnitario || 0);
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar({
      busca: this.filtroBusca || undefined,
      categoria: this.filtroCategoria || undefined,
      situacao: this.filtroSituacao || undefined,
    }).subscribe({
      next: (lista) => this.bens.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.sucesso.set('');
    const v = this.form.getRawValue();
    const dados = {
      descricao: v.descricao,
      categoria: v.categoria,
      quantidade: v.quantidade,
      valorUnitario: v.valorUnitario ?? 0,
      dataAquisicao: v.dataAquisicao || null,
      situacao: v.situacao,
      localizacao: v.localizacao || undefined,
      responsavel: v.responsavel || undefined,
      numeroPatrimonio: v.numeroPatrimonio || undefined,
      observacao: v.observacao || undefined,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Bem atualizado com sucesso.' : 'Bem cadastrado no patrimônio.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(bem: Patrimonio): void {
    this.editandoId.set(bem.id);
    this.sucesso.set('');
    this.form.setValue({
      descricao: bem.descricao,
      categoria: bem.categoria,
      quantidade: Number(bem.quantidade || 1),
      valorUnitario: Number(bem.valorUnitario || 0),
      dataAquisicao: bem.dataAquisicao ? bem.dataAquisicao.substring(0, 10) : '',
      situacao: bem.situacao,
      localizacao: bem.localizacao ?? '',
      responsavel: bem.responsavel ?? '',
      numeroPatrimonio: bem.numeroPatrimonio ?? '',
      observacao: bem.observacao ?? '',
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ categoria: 'MOBILIARIO', quantidade: 1, situacao: 'BOM' });
  }

  excluir(bem: Patrimonio): void {
    if (!confirm(`Excluir o bem "${bem.descricao}" do patrimônio?`)) return;
    this.service.excluir(bem.id).subscribe({
      next: () => {
        this.sucesso.set('Bem excluído do patrimônio.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  /** Gera e baixa o PDF do patrimônio com os filtros atuais da tela. */
  baixarRelatorioPdf(): void {
    this.erro.set('');
    this.gerandoPdf.set(true);
    this.relatorioService.gerarRelatorioPatrimonioPdf({
      busca: this.filtroBusca || undefined,
      categoria: this.filtroCategoria || undefined,
      situacao: this.filtroSituacao || undefined,
    }).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'relatorio-patrimonio.pdf';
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
