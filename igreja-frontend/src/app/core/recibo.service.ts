import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Recibo } from './models';

@Injectable({ providedIn: 'root' })
export class ReciboService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/recibos`;

  listar(): Observable<Recibo[]> {
    return this.http.get<Recibo[]>(this.base);
  }

  cadastrar(recibo: Partial<Recibo>): Observable<Recibo> {
    return this.http.post<Recibo>(this.base, recibo);
  }

  atualizar(id: number, recibo: Partial<Recibo>): Observable<Recibo> {
    return this.http.put<Recibo>(`${this.base}/${id}`, recibo);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  /** Baixa o PDF do recibo, idêntico ao modelo em papel (logo Assembleia de Deus). */
  gerarPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/${id}/pdf`, { responseType: 'blob' });
  }
}
