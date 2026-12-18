import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MembroService } from '../../core/membro.service';
import { RelatorioService } from '../../core/relatorio.service';
import { Membro, mensagemErro, rotuloCargoMembro } from '../../core/models';

/**
 * Consulta Histórico Membro: localizado o membro por nome, o histórico financeiro
 * (dízimos, ofertas e despesas vinculadas a ele, no período filtrado) é gerado
 * somente em PDF — nenhum valor é exibido na tela.
 */
@Component({
  selector: 'app-consulta-por-membro',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './consulta-por-membro.html',
})
export class ConsultaPorMembroComponent {
  private readonly membroService = inject(MembroService);
  private readonly relatorioService = inject(RelatorioService);

  nomeBusca = '';
  filtroInicio = '';
  filtroFim = '';
  /** Marcado = PDF do historico de todos os membros no periodo (dispensa selecionar um membro). */
  todosMembros = false;
  buscando = signal(false);
  buscou = signal(false);
  gerandoPdf = signal(false);
  resultados = signal<Membro[]>([]);
  selecionado = signal<Membro | null>(null);
  erro = signal('');
  sucesso = signal('');

  rotuloCargo = rotuloCargoMembro;

  buscar(): void {
    const nome = this.nomeBusca.trim();
    this.sucesso.set('');
    this.selecionado.set(null);
    if (!nome) {
      this.erro.set('Digite parte do nome do membro para pesquisar.');
      this.resultados.set([]);
      this.buscou.set(false);
      return;
    }
    this.erro.set('');
    this.buscando.set(true);
    this.membroService.listar(nome).subscribe({
      next: (lista) => {
        this.resultados.set(lista);
        this.buscou.set(true);
        this.buscando.set(false);
        // Com um único resultado, ele já fica selecionado para gerar o PDF.
        if (lista.length === 1) {
          this.selecionado.set(lista[0]);
        }
      },
      error: (err) => {
        this.buscando.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  selecionar(membro: Membro): void {
    this.selecionado.set(membro);
    this.sucesso.set('');
  }

  /** Data final máxima permitida na trava de 30 dias (início + 30 dias), para o atributo max do calendário. */
  dataMaximaFim(): string {
    if (!this.filtroInicio) return '';
    const partes = this.filtroInicio.split('-').map(Number);
    if (partes.length !== 3 || partes.some((n) => Number.isNaN(n))) return '';
    const data = new Date(Date.UTC(partes[0], partes[1] - 1, partes[2]));
    data.setUTCDate(data.getUTCDate() + 30);
    return data.toISOString().substring(0, 10);
  }

  limparPeriodo(): void {
    this.filtroInicio = '';
    this.filtroFim = '';
    this.sucesso.set('');
  }

  /**
   * Baixa o PDF do histórico no período filtrado (vazio = todo o histórico):
   * do membro selecionado, ou de todos os membros com movimentos se "Todos os membros" estiver marcado.
   */
  gerarPdf(): void {
    const membro = this.selecionado();
    if (!this.todosMembros && !membro) {
      this.erro.set('Selecione um membro da lista (ou marque "Todos os membros") para gerar o PDF.');
      return;
    }
    if (this.filtroInicio && this.filtroFim && this.filtroInicio > this.filtroFim) {
      this.erro.set('A data inicial não pode ser maior que a data final.');
      return;
    }
    if (this.filtroInicio && this.filtroFim) {
      const dias = Math.round((Date.parse(this.filtroFim) - Date.parse(this.filtroInicio)) / 86400000);
      if (dias > 30) {
        this.erro.set(`Período máximo de 30 dias por consulta (de ${this.filtroInicio} até ${this.filtroFim} são ${dias} dias).`);
        return;
      }
    }
    this.erro.set('');
    this.sucesso.set('');
    this.gerandoPdf.set(true);
    const operacao = this.todosMembros
      ? this.relatorioService.gerarRelatorioConsultaTodosMembrosPdf(
          this.filtroInicio || undefined,
          this.filtroFim || undefined,
        )
      : this.relatorioService.gerarRelatorioConsultaMembroPdf(
          membro!.id,
          this.filtroInicio || undefined,
          this.filtroFim || undefined,
        );
    operacao.subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = this.todosMembros
          ? 'consulta-historico-todos-os-membros.pdf'
          : `consulta-${this.slug(membro!.nome)}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
        this.gerandoPdf.set(false);
        this.sucesso.set(this.todosMembros
          ? 'PDF do histórico de todos os membros gerado com sucesso.'
          : `PDF de ${membro!.nome} gerado com sucesso.`);
      },
      error: (err) => {
        this.gerandoPdf.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  private slug(nome: string): string {
    return nome
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '') || 'membro';
  }
}
