import { Component, computed, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { fechaCorta, pesos } from '../../shared/formato';
import { Hoja } from '../../shared/hoja/hoja';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { enlaceWhatsapp } from '../../shared/whatsapp';
import { Encomienda, EncomiendasApi, EstadoEncomienda } from './data/encomiendas.api';
import { FormularioEncomienda } from './formulario/formulario';

const PASOS: { estado: EstadoEncomienda; nombre: string; plural: string; accion: string }[] = [
  { estado: 'RECEIVED', nombre: 'Recibida', plural: 'Recibidas', accion: '' },
  { estado: 'IN_TRANSIT', nombre: 'En camión', plural: 'En camión', accion: 'Subir al camión' },
  { estado: 'DELIVERED', nombre: 'Entregada', plural: 'Entregadas', accion: 'Marcar entregada' }
];

@Component({
  selector: 'app-encomiendas',
  imports: [FormularioEncomienda, Hoja, Icono],
  template: `
    <div class="pila">
      <div class="cabecera">
        <h1>Encomiendas</h1>
        <button type="button" class="boton" (click)="editando.set('nueva')"><app-icono nombre="mas" />Nueva</button>
      </div>
      <div class="pestanas" role="group" aria-label="Estado">
        @for (p of pasos; track p.estado) {
          <button type="button" [attr.aria-pressed]="estado() === p.estado" (click)="estado.set(p.estado)">{{ p.plural }} ({{ cuantas(p.estado) }})</button>
        }
      </div>
      <label class="buscar"><app-icono nombre="buscar" /><input type="search" aria-label="Buscar por nombre, guía o contenido" placeholder="Nombre, guía o contenido" (input)="texto.set($any($event.target).value)"></label>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      @for (e of visibles(); track e.id) {
        <article class="tarjeta pila junta">
          <div class="cabecera">
            <h2>{{ e.description }}</h2>
            <span class="etiqueta" [class.bien]="e.paid" [class.ojo]="!e.paid">{{ e.paid ? 'Pagada' : 'Por pagar' }} {{ pesos(e.price) }}</span>
          </div>
          <p>De {{ e.senderName }} para {{ e.recipientName }}, {{ e.destination }}</p>
          <p class="suave">Guía {{ e.trackingCode }}{{ e.departureDate ? '. Camión del ' + fechaCorta(e.departureDate) : '' }}{{ e.weightKg ? '. ' + e.weightKg + ' kg' : '' }}{{ e.paidTo ? '. Recibió el pago ' + e.paidTo : '' }}</p>
          <div class="acciones">
            @if (siguiente(e); as s) { <button type="button" class="boton" [disabled]="op.ocupada()" (click)="aplicar(api.cambiarEstado(e.id, s.estado))"><app-icono [nombre]="s.estado === 'IN_TRANSIT' ? 'camion' : 'listo'" />{{ s.accion }}</button> }
            @if (!e.paid) { <button type="button" class="boton claro" [disabled]="op.ocupada()" (click)="aplicar(api.pagar(e.id))">Marcar pagada</button> }
            <a class="boton claro" [href]="mensaje(e)" target="_blank" rel="noopener"><app-icono nombre="mensaje" />Avisar</a>
            <button type="button" class="boton claro" (click)="editando.set(e)"><app-icono nombre="editar" />Datos</button>
            @if (anterior(e); as a) { <button type="button" class="enlace" [disabled]="op.ocupada()" (click)="aplicar(api.cambiarEstado(e.id, a.estado))">Volver a «{{ a.nombre }}»</button> }
            @if (e.paid && auth.esAdmin()) { <button type="button" class="enlace" (click)="quitando.set(e)">Quitar pago</button> }
          </div>
        </article>
      } @empty {
        @if (cargado()) { <p class="vacio">{{ texto() ? 'Nada coincide con la búsqueda.' : 'No hay encomiendas aquí.' }}</p> }
      }
    </div>
    @if (editando(); as e) { <app-formulario-encomienda [encomienda]="e === 'nueva' ? undefined : e" (cerrar)="editando.set(null)" (guardada)="cargar()" /> }
    @if (quitando(); as e) {
      <app-hoja titulo="¿Quitar el pago?" (cerrar)="quitando.set(null)">
        <div class="pila"><p>La guía {{ e.trackingCode }} vuelve a quedar por pagar: {{ pesos(e.price) }}.</p>
          <div class="acciones"><button type="button" class="boton" (click)="aplicar(api.quitarPago(e.id))">Quitar pago</button><button type="button" class="boton claro" (click)="quitando.set(null)">Cancelar</button></div></div>
      </app-hoja>
    }
  `,
  styles: `
    .buscar { display: flex; align-items: center; gap: 8px; padding: 0 12px; border: 1px solid #a9acbd; border-radius: 10px; background: #fff; }
    .buscar:focus-within { outline: 3px solid var(--azul); outline-offset: 2px; }
    .buscar input { flex: 1; min-width: 0; min-height: 46px; border: 0; background: none; outline: none; font-size: 16px; }
  `
})
export class Encomiendas {
  protected readonly api = inject(EncomiendasApi);
  protected readonly auth = inject(AuthService);
  protected readonly op = new Operacion();
  protected readonly pasos = PASOS;
  protected readonly pesos = pesos;
  protected readonly fechaCorta = fechaCorta;
  protected readonly lista = signal<Encomienda[]>([]);
  protected readonly cargado = signal(false);
  protected readonly estado = signal<EstadoEncomienda>('RECEIVED');
  protected readonly texto = signal('');
  protected readonly editando = signal<Encomienda | 'nueva' | null>(null);
  protected readonly quitando = signal<Encomienda | null>(null);
  /** Al buscar se mira en todos los estados: quien pregunta por su guia no sabe en cual va. */
  protected readonly visibles = computed(() => {
    const t = sinTildes(this.texto().trim());
    return this.lista().filter((e) =>
      t ? sinTildes([e.trackingCode, e.senderName, e.recipientName, e.description].join(' ')).includes(t) : e.status === this.estado()
    );
  });

  constructor() {
    this.cargar();
  }

  protected cargar(): void {
    this.op.hacer(this.api.listar(), (lista) => {
      this.lista.set(lista);
      this.editando.set(null);
      this.quitando.set(null);
      this.cargado.set(true);
    });
  }

  protected aplicar(peticion: Observable<Encomienda>): void {
    this.op.hacer(peticion, (nueva) => {
      this.lista.update((lista) => lista.map((e) => (e.id === nueva.id ? nueva : e)));
      this.quitando.set(null);
    });
  }

  protected cuantas(estado: EstadoEncomienda): number {
    return this.lista().filter((e) => e.status === estado).length;
  }

  protected siguiente(e: Encomienda) {
    return PASOS[PASOS.findIndex((p) => p.estado === e.status) + 1];
  }

  protected anterior(e: Encomienda) {
    return PASOS[PASOS.findIndex((p) => p.estado === e.status) - 1];
  }

  protected mensaje(e: Encomienda): string {
    const paso = { RECEIVED: 'ya la recibimos', IN_TRANSIT: 'va en camino', DELIVERED: 'ya fue entregada' }[e.status];
    const pago = e.paid ? 'Está pagada.' : `Está pendiente el pago de ${pesos(e.price)}.`;
    return enlaceWhatsapp(e.recipientPhone || e.senderPhone, `Hola, sobre la encomienda ${e.trackingCode} (${e.description}) para ${e.recipientName}: ${paso}. ${pago} Viajes Marta Cotera.`);
  }
}

function sinTildes(texto: string): string {
  return texto.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
}
