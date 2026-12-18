import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ItemPlanejamento, PlanejamentoOrcamento } from './models';

@Injectable({ providedIn: 'root' })
export class PlanejamentoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/planejamento`;

  listar(): Observable<PlanejamentoOrcamento[]> {
    return this.http.get<PlanejamentoOrcamento[]>(this.base);
  }

  cadastrar(planejamento: Partial<PlanejamentoOrcamento>): Observable<PlanejamentoOrcamento> {
    return this.http.post<PlanejamentoOrcamento>(this.base, planejamento);
  }

  atualizar(id: number, planejamento: Partial<PlanejamentoOrcamento>): Observable<PlanejamentoOrcamento> {
    return this.http.put<PlanejamentoOrcamento>(`${this.base}/${id}`, planejamento);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  listarItens(planejamentoId: number): Observable<ItemPlanejamento[]> {
    return this.http.get<ItemPlanejamento[]>(`${this.base}/${planejamentoId}/itens`);
  }

  cadastrarItem(planejamentoId: number, item: Partial<ItemPlanejamento>): Observable<ItemPlanejamento> {
    return this.http.post<ItemPlanejamento>(`${this.base}/${planejamentoId}/itens`, item);
  }

  atualizarItem(planejamentoId: number, itemId: number, item: Partial<ItemPlanejamento>): Observable<ItemPlanejamento> {
    return this.http.put<ItemPlanejamento>(`${this.base}/${planejamentoId}/itens/${itemId}`, item);
  }

  excluirItem(planejamentoId: number, itemId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${planejamentoId}/itens/${itemId}`);
  }
}
