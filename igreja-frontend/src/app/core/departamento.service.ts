import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Departamento, DepartamentoRequest } from './models';

@Injectable({ providedIn: 'root' })
export class DepartamentoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/departamentos`;

  listar(): Observable<Departamento[]> {
    return this.http.get<Departamento[]>(this.base);
  }

  cadastrar(departamento: DepartamentoRequest): Observable<Departamento> {
    return this.http.post<Departamento>(this.base, departamento);
  }

  atualizar(id: number, departamento: DepartamentoRequest): Observable<Departamento> {
    return this.http.put<Departamento>(`${this.base}/${id}`, departamento);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
