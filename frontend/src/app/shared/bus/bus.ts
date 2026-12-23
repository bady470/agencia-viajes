import { Component, computed, input, output } from '@angular/core';

import { Icono } from '../icono/icono';

export interface Puesto {
  numero: number;
  estado: 'libre' | 'por-pagar' | 'pagado' | 'ocupado';
  /** Para lectores de pantalla: de quien es, cuanto debe... */
  detalle?: string;
}

const NOMBRES = { libre: 'Libre', 'por-pagar': 'Por pagar', pagado: 'Pagado', ocupado: 'Ocupado' };

/** El bus visto desde arriba. Se pueden escoger varios puestos; quien lo usa decide que pasa con cada toque. */
@Component({
  selector: 'app-bus',
  imports: [Icono],
  template: `
    <div class="bus">
      <p class="frente"><app-icono nombre="bus" [lado]="18" /> Frente del bus</p>
      @for (fila of filas(); track $index) {
        <div class="fila">
          @for (p of fila; track p.numero) {
            <button type="button" [class]="p.estado" [disabled]="p.estado === 'ocupado'"
              [attr.aria-pressed]="escogidos().includes(p.numero)"
              [attr.aria-label]="'Puesto ' + p.numero + ', ' + (p.detalle ?? nombres[p.estado])"
              (click)="tocar.emit(p.numero)">{{ p.numero }}</button>
          }
        </div>
      }
    </div>
    <p class="leyenda">
      @for (e of leyenda(); track e) { <span><i [class]="e"></i>{{ nombres[e] }}</span> }
      <span><i class="escogido"></i>Escogido</span>
    </p>
  `,
  styleUrl: './bus.scss'
})
export class Bus {
  readonly puestos = input.required<Puesto[]>();
  readonly escogidos = input<number[]>([]);
  readonly leyenda = input<Puesto['estado'][]>(['libre', 'ocupado']);
  readonly tocar = output<number>();
  protected readonly nombres = NOMBRES;
  protected readonly filas = computed(() =>
    Array.from({ length: Math.ceil(this.puestos().length / 4) }, (_, f) => this.puestos().slice(f * 4, f * 4 + 4))
  );
}
