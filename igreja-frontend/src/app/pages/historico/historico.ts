import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { HistoricoService, HistoricoAlteracao } from '../../core/historico.service';
import { mensagemErro } from '../../core/models';

@Component({
  selector: 'app-historico',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './historico.html',
})
export class HistoricoComponent implements OnInit {
  private readonly service = inject(HistoricoService);
  private readonly fb = inject(FormBuilder);

  linhas = signal<HistoricoAlteracao[]>([]);
  erro = signal('');
  carregando = signal(false);
  /** Paginação: 15 registros por página (pagina 0-based, como na API). */
  readonly tamanhoPagina = 15;
  paginaAtual = signal(0);
  totalPaginas = signal(0);
  totalElementos = signal(0);

  readonly filtros = this.fb.nonNullable.group({
    entidade: [''],
    inicio: [''],
    fim: [''],
    registroId: [null as number | null],
  });

  ngOnInit(): void {
    this.carregar();
  }

  carregar(pagina: number = this.paginaAtual()): void {
    this.erro.set('');
    this.carregando.set(true);
    const v = this.filtros.getRawValue();
    this.service
      .listarPaginado(
        {
          entidade: v.entidade || undefined,
          inicio: v.inicio || undefined,
          fim: v.fim || undefined,
          registroId: v.registroId ?? undefined,
        },
        pagina,
        this.tamanhoPagina,
      )
      .subscribe({
        next: (res) => {
          this.linhas.set(res.conteudo);
          this.paginaAtual.set(res.pagina);
          this.totalPaginas.set(res.totalPaginas);
          this.totalElementos.set(res.totalElementos);
          this.carregando.set(false);
        },
        error: (err) => {
          this.erro.set(mensagemErro(err));
          this.carregando.set(false);
        },
      });
  }

  filtrar(): void {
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

  limpar(): void {
    this.filtros.reset({ entidade: '', inicio: '', fim: '', registroId: null });
    this.filtrar();
  }
}
