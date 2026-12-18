import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

export interface DolarHoje {
  valor: number;
  variacaoPct: number;
  atualizadoEm: string;
}

interface AwesomeUsdBrl {
  USDBRL: {
    bid: string;
    pctChange: string;
    create_date: string;
  };
}

interface TaxaBrasilApi {
  nome: string;
  valor: number;
}

/** Cotações públicas do dia (sem chave): dólar via AwesomeAPI, Selic via BrasilAPI (fonte BCB). */
@Injectable({ providedIn: 'root' })
export class IndicadoresService {
  private readonly http = inject(HttpClient);

  getDolarHoje(): Observable<DolarHoje> {
    return this.http.get<AwesomeUsdBrl>('https://economia.awesomeapi.com.br/last/USD-BRL').pipe(
      map((r) => ({
        valor: Number(r.USDBRL.bid),
        variacaoPct: Number(r.USDBRL.pctChange),
        atualizadoEm: r.USDBRL.create_date,
      })),
    );
  }

  getTaxaSelic(): Observable<number> {
    return this.http.get<TaxaBrasilApi[]>('https://brasilapi.com.br/api/taxas/v1').pipe(
      map((taxas) => {
        const selic = taxas.find((t) => t.nome.trim().toLowerCase() === 'selic');
        if (!selic) {
          throw new Error('Taxa Selic não encontrada na fonte');
        }
        return Number(selic.valor);
      }),
    );
  }
}
