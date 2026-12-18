import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CampanhaService } from '../../core/campanha.service';
import { RelatorioService } from '../../core/relatorio.service';
import {
  Campanha,
  hojeIso,
  mensagemErro,
  rotuloStatusCampanha,
} from '../../core/models';

@Component({
  selector: 'app-campanhas',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './campanhas.html',
})
export class CampanhasComponent implements OnInit {
  private readonly service = inject(CampanhaService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);

  campanhas = signal<Campanha[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);
  gerandoPdfTodas = signal(false);
  gerandoPdfCampanhaId = signal<number | null>(null);

  rotuloStatus = rotuloStatusCampanha;

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    descricao: [''],
    meta: [null as number | null, [Validators.required, Validators.min(0.01)]],
    dataInicio: [hojeIso(), Validators.required],
    dataFim: [this.maisDias(hojeIso(), 30), Validators.required],
    observacao: [''],
  });

  ngOnInit(): void {
    this.carregar();
  }

  private maisDias(iso: string, dias: number): string {
    const d = new Date(`${iso}T00:00:00`);
    d.setDate(d.getDate() + dias);
    return d.toISOString().substring(0, 10);
  }

  totalArrecadado(): number {
    return this.campanhas().reduce((soma, c) => soma + Number(c.totalArrecadado || 0), 0);
  }

  totalMetas(): number {
    return this.campanhas().reduce((soma, c) => soma + Number(c.meta || 0), 0);
  }

  ativas(): number {
    return this.campanhas().filter((c) => c.status === 'ATIVA').length;
  }

  larguraProgresso(campanha: Campanha): number {
    return Math.min(100, Math.max(0, Number(campanha.percentual || 0)));
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar().subscribe({
      next: (lista) => this.campanhas.set(lista),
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
      nome: v.nome,
      descricao: v.descricao || undefined,
      meta: v.meta ?? 0,
      dataInicio: v.dataInicio,
      dataFim: v.dataFim,
      observacao: v.observacao || undefined,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Campanha atualizada.' : 'Campanha criada com a meta.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(campanha: Campanha): void {
    this.editandoId.set(campanha.id);
    this.sucesso.set('');
    this.form.setValue({
      nome: campanha.nome,
      descricao: campanha.descricao ?? '',
      meta: Number(campanha.meta || 0),
      dataInicio: campanha.dataInicio.substring(0, 10),
      dataFim: campanha.dataFim.substring(0, 10),
      observacao: campanha.observacao ?? '',
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ dataInicio: hojeIso(), dataFim: this.maisDias(hojeIso(), 30) });
  }

  excluir(campanha: Campanha): void {
    if (!confirm(`Excluir a campanha "${campanha.nome}"? As ofertas vinculadas ficarão sem campanha.`)) return;
    this.service.excluir(campanha.id).subscribe({
      next: () => {
        this.sucesso.set('Campanha excluída.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  baixarPdfTodas(): void {
    this.erro.set('');
    this.gerandoPdfTodas.set(true);
    this.relatorioService.gerarRelatorioCampanhasPdf().subscribe({
      next: (blob) => {
        this.baixar(blob, 'relatorio-campanhas.pdf');
        this.gerandoPdfTodas.set(false);
      },
      error: (err) => {
        this.gerandoPdfTodas.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  baixarPdfCampanha(campanha: Campanha): void {
    this.erro.set('');
    this.gerandoPdfCampanhaId.set(campanha.id);
    this.relatorioService.gerarRelatorioCampanhaPdf(campanha.id).subscribe({
      next: (blob) => {
        this.baixar(blob, `relatorio-campanha-${campanha.id}.pdf`);
        this.gerandoPdfCampanhaId.set(null);
      },
      error: (err) => {
        this.gerandoPdfCampanhaId.set(null);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  private baixar(blob: Blob, nomeArquivo: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = nomeArquivo;
    a.click();
    URL.revokeObjectURL(url);
  }

  campoInvalido(campo: string): boolean {
    const c = this.form.controls[campo as keyof typeof this.form.controls];
    return c.invalid && c.touched;
  }
}
