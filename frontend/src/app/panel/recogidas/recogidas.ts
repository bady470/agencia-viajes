import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Hoja } from '../../shared/hoja/hoja';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { PuntoRecogida, RecogidasApi } from './data/recogidas.api';

@Component({
  selector: 'app-recogidas',
  imports: [FormsModule, Hoja, Icono],
  template: `
    <div class="pila">
      <div class="cabecera">
        <div><h1>Puntos de recogida</h1><p class="suave">El cliente escoge uno de esta lista al reservar.</p></div>
        <button type="button" class="boton" (click)="abrir()"><app-icono nombre="mas" />Agregar punto</button>
      </div>
      @if (op.error() && !abierta()) { <p class="error" role="alert">{{ op.error() }}</p> }
      <div class="rejilla">
      @for (p of puntos(); track p.id) {
        <div class="tarjeta cabecera">
          <div class="con-icono"><app-icono nombre="lugar" [lado]="24" /><div><h2>{{ p.name }}</h2><p class="suave">{{ p.detail }}</p></div></div>
          <button type="button" class="boton claro" [attr.aria-label]="'Cambiar ' + p.name" (click)="abrir(p)"><app-icono nombre="editar" />Cambiar</button>
        </div>
      } @empty {
        @if (cargado()) { <p class="vacio"><app-icono nombre="lugar" [lado]="28" />Todavía no hay puntos. Mientras no agregues uno, al cliente no se le pregunta.</p> }
      }
      </div>
    </div>
    @if (abierta()) {
      <app-hoja [titulo]="punto ? 'Cambiar el punto' : 'Nuevo punto de recogida'" (cerrar)="abierta.set(false)">
        <form class="pila" (ngSubmit)="guardar()">
          <label class="campo">Nombre<input name="name" [(ngModel)]="nombre" maxlength="120" required></label>
          <label class="campo">Detalle<input name="detail" [(ngModel)]="detalle" maxlength="200"><small>Dirección, referencia u hora de recogida</small></label>
          @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
          <div class="acciones">
            <button class="boton" [disabled]="op.ocupada()">{{ punto ? 'Guardar cambios' : 'Agregar punto' }}</button>
            @if (punto) { <button type="button" class="boton peligro" [disabled]="op.ocupada()" (click)="borrar(punto.id)">Borrar punto</button> }
          </div>
          @if (punto) { <p class="suave">Las reservas que ya lo tienen no cambian.</p> }
        </form>
      </app-hoja>
    }
  `,
  styles: `.con-icono app-icono { color: var(--rosa); }`
})
export class Recogidas {
  private readonly api = inject(RecogidasApi);
  protected readonly op = new Operacion();
  protected readonly puntos = signal<PuntoRecogida[]>([]);
  protected readonly cargado = signal(false);
  protected readonly abierta = signal(false);
  protected punto?: PuntoRecogida;
  protected nombre = '';
  protected detalle = '';

  constructor() {
    this.cargar();
  }

  protected abrir(punto?: PuntoRecogida): void {
    this.op.error.set('');
    this.punto = punto;
    this.nombre = punto?.name ?? '';
    this.detalle = punto?.detail ?? '';
    this.abierta.set(true);
  }

  protected guardar(): void {
    this.op.hacer(this.api.guardar({ name: this.nombre, detail: this.detalle }, this.punto?.id), () => this.cargar());
  }

  protected borrar(id: string): void {
    this.op.hacer(this.api.borrar(id), () => this.cargar());
  }

  private cargar(): void {
    this.op.hacer(this.api.listar(), (p) => {
      this.puntos.set(p);
      this.abierta.set(false);
      this.cargado.set(true);
    });
  }
}
