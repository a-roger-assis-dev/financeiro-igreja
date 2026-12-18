import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Campanha } from './models';

@Injectable({ providedIn: 'root' })
export class CampanhaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/campanhas`;

  listar(): Observable<Campanha[]> {
    return this.http.get<Campanha[]>(this.base);
  }

  cadastrar(campanha: Partial<Campanha>): Observable<Campanha> {
    return this.http.post<Campanha>(this.base, campanha);
  }

  atualizar(id: number, campanha: Partial<Campanha>): Observable<Campanha> {
    return this.http.put<Campanha>(`${this.base}/${id}`, campanha);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
