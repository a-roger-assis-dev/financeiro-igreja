import { Injectable, signal } from '@angular/core';

/**
 * Cards ocultos do Dashboard apenas em memória (sem persistência):
 * ao atualizar a página o serviço é recriado e tudo volta; ao clicar em
 * "Dashboard" no menu, mostrarTodos() restaura os cards na hora.
 */
@Injectable({ providedIn: 'root' })
export class DashboardCardsService {
  private readonly ocultos = signal<ReadonlySet<string>>(new Set());

  estaOculto(id: string): boolean {
    return this.ocultos().has(id);
  }

  ocultar(id: string): void {
    this.ocultos.update((atual) => new Set(atual).add(id));
  }

  mostrar(id: string): void {
    this.ocultos.update((atual) => {
      if (!atual.has(id)) return atual;
      const proximo = new Set(atual);
      proximo.delete(id);
      return proximo;
    });
  }

  mostrarTodos(): void {
    this.ocultos.set(new Set());
  }
}
