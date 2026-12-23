import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { hoy } from '../../../shared/formato';
import { Hoja } from '../../../shared/hoja/hoja';
import { Operacion } from '../../../shared/operacion';
import { DatosViaje, ResumenViaje, Viaje, ViajesApi } from '../data/viajes.api';

@Component({
  selector: 'app-formulario-viaje',
  imports: [FormsModule, Hoja],
  template: `
    <app-hoja [titulo]="viaje() ? 'Cambiar el viaje' : 'Nuevo viaje'" (cerrar)="cerrar.emit()">
      <form class="pila" (ngSubmit)="guardar()">
        <div class="campos">
          <label class="campo">Fecha<input name="date" type="date" [(ngModel)]="datos.date" required></label>
          <label class="campo">Hora de salida<input name="time" type="time" [(ngModel)]="datos.time"><small>Si la sabes</small></label>
          <label class="campo ancho">Sale de<input name="origin" [(ngModel)]="datos.origin" maxlength="120"></label>
          <label class="campo ancho">Va para<input name="destination" [(ngModel)]="datos.destination" maxlength="120" required></label>
          <label class="campo">Precio por puesto<input name="fare" type="number" inputmode="numeric" min="1" step="1" [(ngModel)]="datos.fare" required></label>
          <label class="campo">Puestos del bus<input name="seatCount" type="number" inputmode="numeric" min="1" max="60" [(ngModel)]="datos.seatCount" required></label>
        </div>
        @if (viaje()?.seatsSold) { <p class="suave">Si cambias el precio, a quienes ya reservaron se les respeta el anterior.</p> }
        @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
        <button class="boton ancho" [disabled]="op.ocupada()">{{ viaje() ? 'Guardar cambios' : 'Crear viaje' }}</button>
      </form>
    </app-hoja>
  `
})
export class FormularioViaje implements OnInit {
  readonly viaje = input<ResumenViaje>();
  readonly cerrar = output<void>();
  readonly guardado = output<Viaje>();
  private readonly api = inject(ViajesApi);
  protected readonly op = new Operacion();
  protected datos: Omit<DatosViaje, 'fare'> & { fare: number | null } = {
    date: hoy(), time: null, origin: '', destination: 'Las Flores, Sucre', seatCount: 40, fare: null
  };

  ngOnInit(): void {
    const v = this.viaje();
    if (v) {
      this.datos = { date: v.date, time: v.time, origin: v.origin, destination: v.destination, seatCount: v.seatCount, fare: v.fare };
    }
  }

  protected guardar(): void {
    const datos = { ...this.datos, time: this.datos.time || null, fare: this.datos.fare ?? 0 };
    this.op.hacer(this.api.guardar(datos, this.viaje()?.id), (v) => this.guardado.emit(v));
  }
}
