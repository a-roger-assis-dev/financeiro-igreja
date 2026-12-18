import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Membro, MembroRequest, PaginaMembros } from './models';

@Injectable({ providedIn: 'root' })
export class MembroService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/membros`;

  listar(busca?: string): Observable<Membro[]> {
    let params = new HttpParams();
    if (busca) params = params.set('busca', busca);
    return this.http.get<Membro[]>(this.base, { params });
  }

  listarPaginado(busca: string | undefined, pagina: number, tamanho = 10): Observable<PaginaMembros> {
    let params = new HttpParams().set('pagina', String(pagina)).set('tamanho', String(tamanho));
    if (busca) params = params.set('busca', busca);
    return this.http.get<PaginaMembros>(`${this.base}/paginado`, { params });
  }

  cadastrar(request: MembroRequest): Observable<Membro> {
    return this.http.post<Membro>(this.base, request);
  }

  atualizar(id: number, request: MembroRequest): Observable<Membro> {
    return this.http.put<Membro>(`${this.base}/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
