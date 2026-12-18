import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CategoriaPatrimonio, Patrimonio, SituacaoPatrimonio } from './models';

export interface FiltroPatrimonio {
  busca?: string;
  categoria?: CategoriaPatrimonio;
  situacao?: SituacaoPatrimonio;
}

@Injectable({ providedIn: 'root' })
export class PatrimonioService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/patrimonio`;

  listar(filtro: FiltroPatrimonio = {}): Observable<Patrimonio[]> {
    let params = new HttpParams();
    if (filtro.busca) params = params.set('busca', filtro.busca);
    if (filtro.categoria) params = params.set('categoria', filtro.categoria);
    if (filtro.situacao) params = params.set('situacao', filtro.situacao);
    return this.http.get<Patrimonio[]>(this.base, { params });
  }

  cadastrar(bem: Partial<Patrimonio>): Observable<Patrimonio> {
    return this.http.post<Patrimonio>(this.base, bem);
  }

  atualizar(id: number, bem: Partial<Patrimonio>): Observable<Patrimonio> {
    return this.http.put<Patrimonio>(`${this.base}/${id}`, bem);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
