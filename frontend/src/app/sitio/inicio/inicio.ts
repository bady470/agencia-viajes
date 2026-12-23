import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { fechaLarga, hora, pesos } from '../../shared/formato';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { SitioApi, ViajeAbierto } from '../data/sitio.api';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink, Icono, FormsModule],
  template: `
    <div class="pila">
      <div>
        <h1>¿Cuándo viajas?</h1>
        <p class="suave">Escoge la salida, tus puestos y dónde te recogemos.</p>
      </div>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      @for (v of viajes(); track v.id) {
        <article class="tarjeta">
          <div class="datos">
            <h2>{{ fechaLarga(v.date) }}</h2>
            <p>{{ v.origin ? v.origin + ' a ' : '' }}{{ v.destination }}</p>
            <p class="suave con-icono"><app-icono nombre="reloj" [lado]="16" />{{ v.time ? 'Sale a las ' + hora(v.time) : 'Hora por confirmar' }}</p>
          </div>
          <div class="compra">
            <strong>{{ pesos(v.fare) }}</strong>
            <span class="suave">{{ libres(v) ? libres(v) + ' puestos libres' : 'Sin puestos' }}</span>
          </div>
          @if (libres(v)) { <a class="boton" [routerLink]="['/viaje', v.id]">Escoger puestos<app-icono nombre="seguir" /></a> }
        </article>
      } @empty {
        @if (cargado()) { <p class="vacio">Por ahora no hay viajes programados. Vuelve pronto.</p> }
      }

      <section class="tarjeta pila junta">
        <h2>¿Ya reservaste?</h2>
        @for (c of codigos; track c) {
          <a class="enlace" [routerLink]="['/reserva', c]">Ver la reserva {{ c }}<app-icono nombre="seguir" [lado]="18" /></a>
        }
        <form (ngSubmit)="consultar()">
          <label class="campo">Código de la reserva<input name="codigo" [(ngModel)]="codigo" placeholder="VM-XXXXXXXX" autocapitalize="characters" autocomplete="off"></label>
          <button class="boton claro" [disabled]="!codigo.trim()">Consultar</button>
        </form>
      </section>
    </div>
  `,
  styles: `
    article { display: grid; grid-template-columns: 1fr auto; gap: 12px; }
    article h2::first-letter { text-transform: uppercase; }
    .compra { display: grid; align-content: start; justify-items: end; }
    .compra strong { font-size: 1.3rem; color: var(--rosa); }
    article .boton { grid-column: 1 / -1; }
    form { display: flex; align-items: end; gap: 8px; }
    .campo { flex: 1; }
  `
})
export class Inicio {
  private readonly api = inject(SitioApi);
  private readonly router = inject(Router);
  protected readonly op = new Operacion();
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly viajes = signal<ViajeAbierto[]>([]);
  protected readonly cargado = signal(false);
  protected readonly codigos = this.api.misCodigos();
  protected codigo = '';

  constructor() {
    this.op.hacer(this.api.viajes(), (v) => {
      this.viajes.set(v);
      this.cargado.set(true);
    });
  }

  protected libres(v: ViajeAbierto): number {
    return v.seatCount - v.takenSeats.length;
  }

  protected consultar(): void {
    void this.router.navigate(['/reserva', this.codigo.trim().toUpperCase()]);
  }
}
