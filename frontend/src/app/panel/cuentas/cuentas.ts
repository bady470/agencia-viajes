import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { fechaCorta, pesos } from '../../shared/formato';
import { Operacion } from '../../shared/operacion';
import { Encomienda, EncomiendasApi } from '../encomiendas/data/encomiendas.api';
import { CuentaViaje, ViajesApi } from '../viajes/data/viajes.api';

@Component({
  selector: 'app-cuentas',
  imports: [RouterLink],
  template: `
    <div class="pila">
      <div><h1>Cuentas</h1><p class="suave">Solo tú ves esta página.</p></div>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      @if (cargado()) {
        <section class="tarjeta">
          <h2>Viajes</h2>
          <div class="tabla"><table>
            <thead><tr><th>Salida</th><th class="derecha">Puestos</th><th class="derecha">Recibido</th><th class="derecha">Por cobrar</th></tr></thead>
            <tbody>
              @for (v of viajes(); track v.id) {
                <tr><td><a class="enlace" [routerLink]="['/panel/viajes', v.id]">{{ fechaCorta(v.date) }}</a></td><td class="derecha">{{ v.seatsSold }} de {{ v.seatCount }}</td><td class="derecha">{{ pesos(v.received) }}</td><td class="derecha">{{ pesos(v.pending) }}</td></tr>
              } @empty { <tr><td colspan="4">No hay viajes.</td></tr> }
            </tbody>
            <tfoot><tr><th>Total</th><td></td><td class="derecha"><strong>{{ pesos(recibido()) }}</strong></td><td class="derecha"><strong>{{ pesos(porCobrar()) }}</strong></td></tr></tfoot>
          </table></div>
          @if (liberados()) { <p class="error">Además recibiste {{ pesos(liberados()) }} de puestos que después liberaste. Revisa si hay que devolverlos.</p> }
        </section>
        <section class="tarjeta">
          <h2>Encomiendas</h2>
          <div class="tabla"><table><tbody>
            <tr><td>Recibido</td><td class="derecha"><strong>{{ pesos(suma(true)) }}</strong></td></tr>
            <tr><td>Por cobrar</td><td class="derecha"><strong>{{ pesos(suma(false)) }}</strong></td></tr>
          </tbody></table></div>
        </section>
      }
    </div>
  `
})
export class Cuentas {
  protected readonly op = new Operacion();
  protected readonly fechaCorta = fechaCorta;
  protected readonly pesos = pesos;
  protected readonly cargado = signal(false);
  protected readonly viajes = signal<CuentaViaje[]>([]);
  private readonly encomiendas = signal<Encomienda[]>([]);
  protected readonly recibido = computed(() => this.viajes().reduce((s, v) => s + v.received, 0));
  protected readonly porCobrar = computed(() => this.viajes().reduce((s, v) => s + v.pending, 0));
  protected readonly liberados = computed(() => this.viajes().reduce((s, v) => s + v.receivedFromReleased, 0));

  constructor() {
    this.op.hacer(forkJoin([inject(ViajesApi).cuentas(), inject(EncomiendasApi).listar()]), ([viajes, encomiendas]) => {
      this.viajes.set(viajes);
      this.encomiendas.set(encomiendas);
      this.cargado.set(true);
    });
  }

  protected suma(pagadas: boolean): number {
    return this.encomiendas().filter((e) => e.paid === pagadas).reduce((s, e) => s + e.price, 0);
  }
}
