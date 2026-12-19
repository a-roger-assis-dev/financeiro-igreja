import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DepartamentoService } from '../../core/departamento.service';
import { MembroService } from '../../core/membro.service';
import { Departamento, Membro, TIPOS_OFERTA, TipoOferta, mensagemErro, rotuloTipoOferta } from '../../core/models';

@Component({
  selector: 'app-departamentos',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './departamentos.html',
  styles: [`
    .check-membro {
      display: flex;
      align-items: center;
      gap: .55rem;
      margin: 0;
      padding: .25rem .15rem;
      font-weight: 500;
      color: inherit;
      cursor: pointer;
    }
    .check-membro input[type="checkbox"] {
      width: 1rem;
      height: 1rem;
      margin: 0;
      padding: 0;
      flex: 0 0 auto;
    }
  `],
})
export class DepartamentosComponent implements OnInit {
  private readonly service = inject(DepartamentoService);
  private readonly membroService = inject(MembroService);
  private readonly fb = inject(FormBuilder);

  departamentos = signal<Departamento[]>([]);
  membros = signal<Membro[]>([]);
  buscaMembro = signal('');
  selecionados = signal<number[]>([]);
  erro = signal('');
  sucesso = signal('');
  editandoId = signal<number | null>(null);

  readonly membrosFiltrados = computed(() => {
    const termo = this.normalizar(this.buscaMembro());
    if (!termo) return this.membros();
    return this.membros().filter((m) => this.normalizar(m.nome).includes(termo));
  });

  readonly tiposOferta = TIPOS_OFERTA;

  readonly form = this.fb.nonNullable.group({
    nome: ['', Validators.required],
    responsaveisIds: [[] as number[], Validators.required],
    tipoOferta: ['' as TipoOferta | ''],
    descricao: [''],
  });

  ngOnInit(): void {
    this.carregar();
    this.carregarMembros();
  }

  carregar(): void {
    this.erro.set('');
    this.service.listar().subscribe({
      next: (lista) => this.departamentos.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  carregarMembros(): void {
    this.membroService.listar().subscribe({
      next: (lista) => this.membros.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  isResponsavelSelecionado(id: number): boolean {
    return this.selecionados().includes(id);
  }

  alternarResponsavel(id: number, evento: Event): void {
    const marcado = (evento.target as HTMLInputElement).checked;
    const atuais = this.selecionados();
    const proximos = marcado ? [...atuais, id] : atuais.filter((x) => x !== id);
    this.definirSelecionados(proximos);
  }

  removerResponsavel(id: number): void {
    this.definirSelecionados(this.selecionados().filter((x) => x !== id));
  }

  private definirSelecionados(ids: number[]): void {
    this.selecionados.set(ids);
    this.form.controls.responsaveisIds.setValue(ids);
    this.form.controls.responsaveisIds.markAsTouched();
  }

  nomeMembro(id: number): string {
    return this.membros().find((m) => m.id === id)?.nome ?? `Membro #${id}`;
  }

  private normalizar(texto: string | null | undefined): string {
    return (texto ?? '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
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
      responsaveisIds: v.responsaveisIds,
      tipoOferta: v.tipoOferta || null,
      descricao: v.descricao || null,
    };
    const id = this.editandoId();
    const operacao = id ? this.service.atualizar(id, dados) : this.service.cadastrar(dados);
    operacao.subscribe({
      next: () => {
        this.sucesso.set(id ? 'Departamento atualizado.' : 'Departamento cadastrado.');
        this.cancelar();
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  editar(departamento: Departamento): void {
    this.editandoId.set(departamento.id);
    this.sucesso.set('');
    const ids = departamento.responsaveis.map((r) => r.id);
    this.form.setValue({
      nome: departamento.nome,
      responsaveisIds: ids,
      tipoOferta: departamento.tipoOferta ?? '',
      descricao: departamento.descricao ?? '',
    });
    this.selecionados.set(ids);
    this.buscaMembro.set('');
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset({ nome: '', responsaveisIds: [], tipoOferta: '', descricao: '' });
    this.selecionados.set([]);
    this.buscaMembro.set('');
  }

  excluir(departamento: Departamento): void {
    if (!confirm(`Excluir o departamento "${departamento.nome}"?`)) return;
    this.service.excluir(departamento.id).subscribe({
      next: () => {
        this.sucesso.set('Departamento excluído.');
        this.carregar();
      },
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  nomesResponsaveis(departamento: Departamento): string {
    return departamento.responsaveis.map((r) => r.nome).join(', ');
  }

  rotuloOferta(departamento: Departamento): string {
    return departamento.tipoOferta ? rotuloTipoOferta(departamento.tipoOferta) : '—';
  }

  campoInvalido(campo: string): boolean {
    const c = this.form.controls[campo as keyof typeof this.form.controls];
    return c.invalid && c.touched;
  }
}
