import {
  Component,
  ElementRef,
  HostListener,
  Input,
  OnChanges,
  SimpleChanges,
  ViewChild,
  forwardRef,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { Membro, rotuloCargoMembro } from '../core/models';

/**
 * Campo de seleção de membro com autocomplete (substitui o <select>).
 * Integra-se a Reactive Forms e NgModel via ControlValueAccessor; o valor
 * vinculado é o id do membro em string (ou '' quando vazio).
 */
@Component({
  selector: 'app-membro-autocomplete',
  standalone: true,
  imports: [CommonModule],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => MembroAutocompleteComponent),
      multi: true,
    },
  ],
  template: `
    <div class="membro-autocomplete" (focusout)="aoSairDoCampo($event)">
      <div class="busca-campo">
        <svg class="icone busca-icone" viewBox="0 0 24 24" fill="none" stroke="currentColor"
             stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>
        </svg>
        <input #campo [id]="inputId" type="text" role="combobox" autocomplete="off"
               aria-autocomplete="list" [attr.aria-label]="ariaLabel"
               [attr.aria-controls]="listaId" [attr.aria-expanded]="aberto()"
               [attr.aria-activedescendant]="idOpcaoAtiva()"
               [disabled]="desabilitado"
               [placeholder]="placeholder"
               [value]="texto"
               (input)="aoDigitar($event)"
               (focus)="aoFocar()"
               (keydown)="aoTeclar($event)" />
        @if (texto && !desabilitado) {
          <button type="button" class="btn-limpar-busca" (click)="limpar()"
                  title="Limpar seleção de membro" aria-label="Limpar seleção de membro">
            <svg class="icone" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                 stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6 6 18"/></svg>
          </button>
        }
      </div>
      @if (aberto()) {
        <ul class="busca-sugestoes" [id]="listaId" role="listbox" [ngStyle]="estiloDropdown()"
            [attr.aria-label]="ariaLabel">
          @if (sugestoes().length === 0) {
            <li class="sugestao-vazia">Nenhum membro encontrado.</li>
          } @else {
            @for (m of sugestoes(); track m.id; let i = $index) {
              <li role="option" [id]="idOpcao(m)"
                  [attr.aria-selected]="indice() === i"
                  [class.ativa]="indice() === i"
                  (mousedown)="$event.preventDefault()"
                  (mouseenter)="indice.set(i)"
                  (click)="selecionar(m)">
                <span class="sugestao-nome">{{ m.nome }}</span>
                <span class="sugestao-meta">
                  {{ rotuloCargo(m.cargo) }}
                  @if (m.email) { · {{ m.email }} }
                  @if (m.cpf) { · CPF {{ m.cpf }} }
                </span>
              </li>
            }
          }
        </ul>
      }
    </div>
  `,
})
export class MembroAutocompleteComponent implements ControlValueAccessor, OnChanges {
  @Input() membros: Membro[] = [];
  @Input() inputId = 'membro-autocomplete';
  @Input() placeholder = 'Digite o nome, e-mail ou CPF';
  @Input() ariaLabel = 'Membro';
  @Input() listaId = 'membro-autocomplete-lista';

  @ViewChild('campo') campo?: ElementRef<HTMLInputElement>;

  readonly aberto = signal(false);
  readonly sugestoes = signal<Membro[]>([]);
  readonly indice = signal(-1);
  readonly estiloDropdown = signal<Record<string, string>>({});

  texto = '';
  desabilitado = false;
  private valor = '';
  private onChange: (valor: string) => void = () => {};
  private onTouched: () => void = () => {};

  readonly rotuloCargo = rotuloCargoMembro;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['membros'] && this.valor) {
      this.sincronizarTexto();
    }
  }

  writeValue(valor: string | number | null): void {
    this.valor = valor === null || valor === undefined ? '' : String(valor);
    if (!this.valor) {
      this.texto = '';
      this.fechar();
      return;
    }
    this.sincronizarTexto();
  }

  registerOnChange(fn: (valor: string) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.desabilitado = isDisabled;
    if (isDisabled) this.fechar();
  }

  private sincronizarTexto(): void {
    if (!this.valor) return;
    const m = this.membros.find((x) => String(x.id) === this.valor);
    if (m) this.texto = m.nome;
  }

  private normalizar(v: string | null | undefined): string {
    return (v ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  }

  private filtrar(termo: string): Membro[] {
    const q = this.normalizar(termo.trim());
    const digitos = (termo.match(/\d/g) ?? []).join('');
    const lista = !q
      ? this.membros
      : this.membros.filter((m) => {
          const cpf = (m.cpf ?? '').replace(/\D/g, '');
          return this.normalizar(m.nome).includes(q)
            || this.normalizar(m.email).includes(q)
            || (digitos.length > 0 && cpf.includes(digitos));
        });
    return lista.slice(0, 8);
  }

  aoFocar(): void {
    if (this.desabilitado) return;
    this.abrir(this.filtrar(this.texto));
  }

  aoDigitar(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.texto = input.value;
    // Enquanto o usuário digita, ainda não há seleção válida.
    if (this.valor) {
      this.valor = '';
      this.onChange('');
    }
    this.abrir(this.filtrar(this.texto));
  }

  aoTeclar(event: KeyboardEvent): void {
    const sugestoes = this.sugestoes();
    if (event.key === 'ArrowDown') {
      event.preventDefault();
      if (!this.aberto()) {
        this.abrir(this.filtrar(this.texto));
        return;
      }
      if (sugestoes.length > 0) {
        this.indice.update((i) => (i + 1) % sugestoes.length);
      }
    } else if (event.key === 'ArrowUp') {
      event.preventDefault();
      if (sugestoes.length > 0) {
        this.indice.update((i) => (i - 1 + sugestoes.length) % sugestoes.length);
      }
    } else if (event.key === 'Enter') {
      if (!this.aberto()) return;
      event.preventDefault();
      const i = this.indice();
      const alvo = sugestoes[i] ?? (sugestoes.length === 1 ? sugestoes[0] : null);
      if (alvo) {
        this.selecionar(alvo);
      } else {
        this.fechar();
      }
    } else if (event.key === 'Escape') {
      if (this.aberto()) {
        event.preventDefault();
        this.fechar();
      }
    }
  }

  aoSairDoCampo(event: FocusEvent): void {
    const atual = event.currentTarget as HTMLElement | null;
    const destino = event.relatedTarget as Node | null;
    if (atual && destino && atual.contains(destino)) return;
    this.fechar();
    this.resolverTextoNoBlur();
    this.onTouched();
  }

  selecionar(membro: Membro): void {
    this.valor = String(membro.id);
    this.texto = membro.nome;
    this.onChange(this.valor);
    this.onTouched();
    this.fechar();
  }

  limpar(): void {
    this.valor = '';
    this.texto = '';
    this.onChange('');
    this.onTouched();
    this.fechar();
    this.campo?.nativeElement.focus();
  }

  private resolverTextoNoBlur(): void {
    const termo = this.normalizar(this.texto.trim());
    if (termo) {
      const exato = this.membros.find((m) => this.normalizar(m.nome) === termo);
      if (exato) {
        this.valor = String(exato.id);
        this.texto = exato.nome;
        this.onChange(this.valor);
        return;
      }
    }
    const atual = this.membros.find((m) => String(m.id) === this.valor);
    this.texto = atual ? atual.nome : '';
  }

  private abrir(lista: Membro[]): void {
    this.sugestoes.set(lista);
    this.indice.set(-1);
    this.aberto.set(true);
    this.posicionarDropdown();
  }

  private fechar(): void {
    this.aberto.set(false);
    this.indice.set(-1);
  }

  private posicionarDropdown(): void {
    const el = this.campo?.nativeElement;
    if (!el) return;
    const r = el.getBoundingClientRect();
    const espacoAbaixo = window.innerHeight - r.bottom;
    const abrirParaCima = espacoAbaixo < 260 && r.top > espacoAbaixo;
    const estilo: Record<string, string> = {
      position: 'fixed',
      left: `${r.left}px`,
      width: `${r.width}px`,
      right: 'auto',
      'z-index': '1000',
    };
    if (abrirParaCima) {
      estilo['top'] = 'auto';
      estilo['bottom'] = `${window.innerHeight - r.top + 6}px`;
    } else {
      estilo['bottom'] = 'auto';
      estilo['top'] = `${r.bottom + 6}px`;
    }
    this.estiloDropdown.set(estilo);
  }

  idOpcao(m: Membro): string {
    return `${this.listaId}-${m.id}`;
  }

  idOpcaoAtiva(): string | null {
    const i = this.indice();
    const m = i >= 0 ? this.sugestoes()[i] : null;
    return m ? this.idOpcao(m) : null;
  }

  @HostListener('window:resize')
  aoRedimensionar(): void {
    if (this.aberto()) this.posicionarDropdown();
  }

  @HostListener('window:scroll')
  aoRolar(): void {
    if (this.aberto()) this.posicionarDropdown();
  }
}
