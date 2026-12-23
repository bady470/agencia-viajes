import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { pesos } from '../../../shared/formato';
import { Hoja } from '../../../shared/hoja/hoja';
import { Operacion } from '../../../shared/operacion';
import { PuntoRecogida, RecogidasApi } from '../../recogidas/data/recogidas.api';
import { Reserva, Viaje, ViajesApi } from '../data/viajes.api';

/** Datos de quien viaja: para reservar varios puestos libres o corregir uno ya reservado. */
@Component({
  selector: 'app-pasajeros',
  imports: [FormsModule, Hoja],
  template: `
    <app-hoja [titulo]="reserva() ? 'Datos del puesto ' + reserva()!.seat : puestos().length === 1 ? 'Reservar el puesto ' + puestos()[0] : 'Reservar ' + puestos().length + ' puestos'" (cerrar)="cerrar.emit()">
      <form class="pila" (ngSubmit)="guardar()">
        @if (puestos().length > 1) { <p class="suave">Solo el primer nombre es obligatorio. Los que dejes en blanco quedan como sus acompañantes.</p> }
        @for (p of puestos(); track p; let i = $index) {
          <div class="campos">
            <label class="campo">{{ puestos().length > 1 ? 'Puesto ' + p + ': nombre' : 'Nombre' }}<input [name]="'nombre' + i" [(ngModel)]="personas[i].nombre" maxlength="120" [required]="i === 0" autocomplete="off"></label>
            <label class="campo">Cédula<input [name]="'cedula' + i" [(ngModel)]="personas[i].cedula" maxlength="30" autocomplete="off"></label>
          </div>
        }
        <div class="campos">
          <label class="campo">Celular<input name="telefono" type="tel" [(ngModel)]="telefono" maxlength="20" autocomplete="off"></label>
          <label class="campo">Lo recogemos en
            <select name="recogida" [(ngModel)]="recogida">
              <option value="">Sin definir</option>
              @if (anterior) { <option [value]="anterior">{{ anterior }}</option> }
              @for (r of recogidas(); track r.id) { @if (r.name !== anterior) { <option [value]="r.name">{{ r.name }}</option> } }
            </select>
          </label>
        </div>
        @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
        <button class="boton ancho" [disabled]="op.ocupada()">{{ reserva() ? 'Guardar cambios' : 'Reservar por ' + pesos(puestos().length * viaje().trip.fare) }}</button>
      </form>
    </app-hoja>
  `
})
export class Pasajeros implements OnInit {
  readonly viaje = input.required<Viaje>();
  readonly puestos = input.required<number[]>();
  readonly reserva = input<Reserva>();
  readonly cerrar = output<void>();
  readonly guardado = output<Viaje>();
  private readonly api = inject(ViajesApi);
  protected readonly op = new Operacion();
  protected readonly pesos = pesos;
  protected readonly recogidas = signal<PuntoRecogida[]>([]);
  protected personas: { nombre: string; cedula: string }[] = [];
  protected telefono = '';
  protected recogida = '';
  /** El punto que ya tenia la reserva: puede que lo hayan borrado de la lista. */
  protected anterior = '';

  constructor() {
    inject(RecogidasApi).listar().subscribe({ next: (r) => this.recogidas.set(r), error: () => this.recogidas.set([]) });
  }

  ngOnInit(): void {
    const r = this.reserva();
    this.personas = this.puestos().map(() => ({ nombre: r?.name ?? '', cedula: r?.document ?? '' }));
    this.telefono = r?.phone ?? '';
    this.recogida = this.anterior = r?.boardingPoint ?? '';
  }

  protected guardar(): void {
    const principal = this.personas[0].nombre.trim();
    const comun = { phone: this.telefono, boardingPoint: this.recogida };
    const pasajeros = this.personas.map((p) => ({
      name: p.nombre.trim() || (principal && `Acompañante de ${principal}`.slice(0, 120)),
      document: p.cedula,
      ...comun
    }));
    const id = this.viaje().trip.id;
    const reserva = this.reserva();
    const peticion = reserva
      ? this.api.cambiarPasajero(id, reserva.id, pasajeros[0])
      : this.api.reservar(id, pasajeros.map((p, i) => ({ ...p, seat: this.puestos()[i] })));
    this.op.hacer(peticion, (v) => this.guardado.emit(v));
  }
}
