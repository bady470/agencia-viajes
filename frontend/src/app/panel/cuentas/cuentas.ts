import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { fechaCorta, hoy, pesos } from '../../shared/formato';
import { Operacion } from '../../shared/operacion';
import { Encomienda, EncomiendasApi } from '../encomiendas/data/encomiendas.api';
import { CuentaViaje, PagoRecibido, ViajesApi } from '../viajes/data/viajes.api';

type Periodo = 'hoy' | 'semana' | 'mes' | 'todo';

interface Movimiento {
  id: string;
  cuando: string;
  quien: string;
  concepto: string;
  medio: string;
  valor: number;
}

/** Solo cuenta lo que ya esta marcado como pagado, en la fecha en que se marco. */
@Component({
  selector: 'app-cuentas',
  imports: [DatePipe, RouterLink],
  template: `
    <div class="pila">
      <div><h1>Ingresos</h1><p class="suave">Aquí solo cuenta lo que ya está marcado como pagado. Solo tú ves esta página.</p></div>
      <div class="pestanas" role="group" aria-label="De qué fechas">
        @for (p of periodos; track p.id) { <button type="button" [attr.aria-pressed]="periodo() === p.id" (click)="periodo.set(p.id)">{{ p.nombre }}</button> }
      </div>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      @if (cargado()) {
        <div class="totales">
          <p class="recibido"><span>Has recibido</span><strong>{{ pesos(total(movimientos())) }}</strong></p>
          <p class="pendiente"><span>Te deben, de todas las fechas</span><strong>{{ pesos(deuda()) }}</strong></p>
        </div>
        @if (liberados()) { <p class="error">Aparte recibiste {{ pesos(liberados()) }} de puestos que después liberaste. No están en el total: revisa si hay que devolverlos.</p> }
        <div class="dos">
        <section class="tarjeta">
          <h2>Pagos recibidos</h2>
          <ul>
            @for (m of movimientos().slice(0, visibles()); track m.id) {
              <li><div><strong>{{ m.quien }}</strong><p class="suave">{{ m.concepto }}{{ m.medio === 'Encomiendas' ? '' : '. ' + m.medio }}</p><p class="suave">{{ m.cuando | date: 'EEE d MMM, h:mm a' }}</p></div><strong class="valor">{{ pesos(m.valor) }}</strong></li>
            } @empty { <li class="suave">No hay pagos en estas fechas.</li> }
          </ul>
          @if (movimientos().length > visibles()) { <button type="button" class="enlace" (click)="visibles.set(visibles() + 50)">Ver más pagos</button> }
        </section>
        <div class="pila">
        <section class="tarjeta pila">
          <h2>Cómo te pagaron</h2>
          <dl>
            @for (m of medios(); track m.nombre) { <div><dt>{{ m.nombre }}</dt><dd>{{ pesos(m.valor) }}</dd></div> }
          </dl>
        </section>
        <section class="tarjeta">
          <h2>Cuánto deja cada viaje</h2>
          <div class="tabla"><table>
            <thead><tr><th>Salida</th><th class="derecha">Puestos</th><th class="derecha">Recibido</th><th class="derecha">Por cobrar</th></tr></thead>
            <tbody>
              @for (v of viajes(); track v.id) {
                <tr><td><a class="enlace" [routerLink]="['/panel/viajes', v.id]">{{ fechaCorta(v.date) }}</a></td><td class="derecha">{{ v.seatsSold }} de {{ v.seatCount }}</td><td class="derecha">{{ pesos(v.received) }}</td><td class="derecha">{{ pesos(v.pending) }}</td></tr>
              } @empty { <tr><td colspan="4">No hay viajes.</td></tr> }
            </tbody>
          </table></div>
        </section>
        </div>
        </div>
      }
    </div>
  `,
  styles: `
    .pestanas { width: min(520px, 100%); }
    .totales { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; }
    .totales p { display: grid; align-content: space-between; gap: 6px; padding: 16px; border-radius: 14px; }
    .totales strong { font: 700 2.1rem/1 var(--titulos); }
    .recibido { background: var(--verde); color: #fff; }
    .pendiente { background: var(--ambar-claro); color: var(--ambar); }
    dl { display: grid; gap: 8px; margin: 0; }
    dl div, li { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
    dd { margin: 0; font-weight: 600; }
    ul { margin: 8px 0 0; padding: 0; list-style: none; }
    li { padding: 12px 0; border-top: 1px solid var(--borde); }
    .valor { color: var(--verde); font: 700 1.35rem/1 var(--titulos); }
  `
})
export class Cuentas {
  protected readonly op = new Operacion();
  protected readonly fechaCorta = fechaCorta;
  protected readonly pesos = pesos;
  protected readonly periodos: { id: Periodo; nombre: string }[] = [
    { id: 'hoy', nombre: 'Hoy' },
    { id: 'semana', nombre: '7 días' },
    { id: 'mes', nombre: 'Este mes' },
    { id: 'todo', nombre: 'Todo' }
  ];
  protected readonly periodo = signal<Periodo>('mes');
  protected readonly visibles = signal(50);
  protected readonly cargado = signal(false);
  protected readonly viajes = signal<CuentaViaje[]>([]);
  private readonly pagos = signal<PagoRecibido[]>([]);
  private readonly encomiendas = signal<Encomienda[]>([]);

  private readonly desde = computed(() => {
    const ahora = new Date();
    switch (this.periodo()) {
      case 'hoy':
        return hoy(ahora);
      case 'semana':
        return hoy(new Date(ahora.getFullYear(), ahora.getMonth(), ahora.getDate() - 6));
      case 'mes':
        return hoy(ahora).slice(0, 8) + '01';
      default:
        return '';
    }
  });
  private readonly pagosDelPeriodo = computed(() => this.pagos().filter((p) => hoy(new Date(p.paidAt)) >= this.desde()));

  protected readonly movimientos = computed<Movimiento[]>(() => [
    ...this.pagosDelPeriodo().filter((p) => !p.released).map((p) => ({
      id: p.tripId + p.seat,
      cuando: p.paidAt,
      quien: p.name,
      concepto: `Puesto ${p.seat}, viaje del ${fechaCorta(p.date)}`,
      medio: p.method === 'CASH' ? 'Efectivo' : 'Nequi, llave o QR',
      valor: p.amount
    })),
    ...this.encomiendas().filter((e) => e.paidAt && hoy(new Date(e.paidAt)) >= this.desde()).map((e) => ({
      id: e.id,
      cuando: e.paidAt!,
      quien: e.senderName,
      concepto: `Encomienda ${e.trackingCode}`,
      medio: 'Encomiendas',
      valor: e.price
    }))
  ].sort((a, b) => Date.parse(b.cuando) - Date.parse(a.cuando)));

  /** De las encomiendas no se anota el medio de pago, por eso van aparte. */
  protected readonly medios = computed(() =>
    [['Viajes en efectivo', 'Efectivo'], ['Viajes por Nequi, llave o QR', 'Nequi, llave o QR'], ['Encomiendas', 'Encomiendas']]
      .map(([nombre, medio]) => ({ nombre, valor: this.total(this.movimientos().filter((m) => m.medio === medio)) }))
  );
  protected readonly liberados = computed(() => this.pagosDelPeriodo().filter((p) => p.released).reduce((s, p) => s + p.amount, 0));
  protected readonly deuda = computed(() =>
    this.viajes().reduce((s, v) => s + v.pending, 0) + this.encomiendas().filter((e) => !e.paid).reduce((s, e) => s + e.price, 0)
  );

  constructor() {
    const viajes = inject(ViajesApi);
    this.op.hacer(forkJoin([viajes.cuentas(), viajes.pagos(), inject(EncomiendasApi).listar()]), ([cuentas, pagos, encomiendas]) => {
      this.viajes.set(cuentas);
      this.pagos.set(pagos);
      this.encomiendas.set(encomiendas);
      this.cargado.set(true);
    });
  }

  protected total(lista: Movimiento[]): number {
    return lista.reduce((s, m) => s + m.valor, 0);
  }
}
