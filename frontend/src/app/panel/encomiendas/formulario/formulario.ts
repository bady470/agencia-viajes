import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Hoja } from '../../../shared/hoja/hoja';
import { Operacion } from '../../../shared/operacion';
import { DatosEncomienda, Encomienda, EncomiendasApi } from '../data/encomiendas.api';

@Component({
  selector: 'app-formulario-encomienda',
  imports: [FormsModule, Hoja],
  template: `
    <app-hoja [titulo]="encomienda() ? 'Cambiar la guía ' + encomienda()!.trackingCode : 'Nueva encomienda'" (cerrar)="cerrar.emit()">
      <form class="pila" (ngSubmit)="guardar()">
        <h3>Quién envía</h3>
        <div class="campos">
          <label class="campo">Nombre<input name="senderName" [(ngModel)]="datos.senderName" maxlength="120" autocomplete="off" required></label>
          <label class="campo">Celular<input name="senderPhone" type="tel" [(ngModel)]="datos.senderPhone" maxlength="20" autocomplete="off"></label>
        </div>
        <h3>Quién recibe</h3>
        <div class="campos">
          <label class="campo">Nombre<input name="recipientName" [(ngModel)]="datos.recipientName" maxlength="120" autocomplete="off" required></label>
          <label class="campo">Celular<input name="recipientPhone" type="tel" [(ngModel)]="datos.recipientPhone" maxlength="20" autocomplete="off"></label>
        </div>
        <h3>Qué se envía</h3>
        <div class="campos">
          <label class="campo ancho">Descripción<input name="description" [(ngModel)]="datos.description" maxlength="120" autocomplete="off" required></label>
          <label class="campo">Destino<input name="destination" [(ngModel)]="datos.destination" maxlength="120" required></label>
          <label class="campo">Fecha del camión<input name="departureDate" type="date" [(ngModel)]="datos.departureDate" required></label>
          <label class="campo">Peso en kilos<input name="weightKg" type="number" inputmode="decimal" min="0" step="0.1" [(ngModel)]="datos.weightKg"></label>
          <label class="campo">Valor del envío<input name="price" type="number" inputmode="numeric" min="0" step="1" [(ngModel)]="precio" required></label>
        </div>
        @if (!encomienda()) { <label class="casilla"><input name="pagada" type="checkbox" [(ngModel)]="pagada">Ya está pagada</label> }
        @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
        <button class="boton ancho" [disabled]="op.ocupada()">{{ encomienda() ? 'Guardar cambios' : 'Registrar encomienda' }}</button>
      </form>
    </app-hoja>
  `
})
export class FormularioEncomienda implements OnInit {
  readonly encomienda = input<Encomienda>();
  readonly cerrar = output<void>();
  readonly guardada = output<void>();
  private readonly api = inject(EncomiendasApi);
  protected readonly op = new Operacion();
  protected datos: Omit<DatosEncomienda, 'price'> = {
    senderName: '', senderPhone: '', recipientName: '', recipientPhone: '', destination: 'Las Flores, Sucre',
    departureDate: null, description: '', weightKg: null
  };
  protected precio: number | null = null;
  protected pagada = false;

  ngOnInit(): void {
    const e = this.encomienda();
    if (e) {
      this.datos = {
        senderName: e.senderName, senderPhone: e.senderPhone, recipientName: e.recipientName, recipientPhone: e.recipientPhone,
        destination: e.destination, departureDate: e.departureDate, description: e.description, weightKg: e.weightKg
      };
      this.precio = e.price;
    }
  }

  protected guardar(): void {
    const datos = { ...this.datos, departureDate: this.datos.departureDate || null, price: this.precio ?? 0 };
    const e = this.encomienda();
    this.op.hacer(e ? this.api.cambiar(e.id, datos) : this.api.registrar(datos, this.pagada), () => this.guardada.emit());
  }
}
