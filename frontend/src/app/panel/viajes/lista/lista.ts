import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../../core/auth/auth.service';
import { DatosPagoApi, tieneMedios } from '../../../shared/datos-pago.api';
import { fechaLarga, hora, hoy, pesos } from '../../../shared/formato';
import { Icono } from '../../../shared/icono/icono';
import { Operacion } from '../../../shared/operacion';
import { ResumenViaje, ViajesApi } from '../data/viajes.api';
import { FormularioViaje } from '../formulario/formulario';

@Component({
  selector: 'app-lista-viajes',
  imports: [FormularioViaje, Icono, RouterLink],
  template: `
    <div class="pila">
      <div class="cabecera">
        <h1>Viajes</h1>
        @if (auth.esAdmin()) { <button type="button" class="boton" (click)="creando.set(true)"><app-icono nombre="mas" />Nuevo viaje</button> }
      </div>
      @if (faltaPago()) {
        <a class="aviso" routerLink="/panel/pagos">
          <app-icono nombre="pago" [lado]="26" />
          <span><strong>Pon tu Nequi, tu llave o tu QR</strong>Sin eso, tus clientes no ven el botón de pagar.</span>
          <app-icono nombre="seguir" />
        </a>
      }
      <div class="pestanas" role="group" aria-label="Qué viajes ver">
        <button type="button" [attr.aria-pressed]="!pasados()" (click)="pasados.set(false)">Próximos</button>
        <button type="button" [attr.aria-pressed]="pasados()" (click)="pasados.set(true)">Anteriores</button>
      </div>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      @for (v of visibles(); track v.id) {
        <a class="tarjeta" [routerLink]="['/panel/viajes', v.id]">
          <div>
            <h2>{{ fechaLarga(v.date) }}</h2>
            <p>{{ v.destination }}{{ v.time ? ', ' + hora(v.time) : '' }}</p>
          </div>
          <app-icono nombre="seguir" [lado]="24" />
          <div class="ocupacion" aria-hidden="true"><i [style.width.%]="(v.seatsPaid * 100) / v.seatCount"></i><i class="debe" [style.width.%]="((v.seatsSold - v.seatsPaid) * 100) / v.seatCount"></i></div>
          <p class="suave">{{ v.seatCount - v.seatsSold }} libres, {{ v.seatsSold - v.seatsPaid }} por pagar, {{ v.seatsPaid }} pagados. {{ pesos(v.fare) }} el puesto.</p>
        </a>
      } @empty {
        @if (cargado()) { <p class="vacio">{{ pasados() ? 'Todavía no hay viajes anteriores.' : auth.esAdmin() ? 'No hay viajes programados. Crea el primero con «Nuevo viaje».' : 'No hay viajes programados.' }}</p> }
      }
    </div>
    @if (creando()) { <app-formulario-viaje (cerrar)="creando.set(false)" (guardado)="abrir($event.trip.id)" /> }
  `,
  styles: `
    .aviso { display: flex; align-items: center; gap: 14px; padding: 14px 16px; border-radius: 14px; background: var(--ambar-claro); color: var(--ambar); text-decoration: none; }
    .aviso span { display: grid; flex: 1; }
    a.tarjeta { display: grid; grid-template-columns: 1fr auto; align-items: center; gap: 10px; color: inherit; text-decoration: none; }
    a.tarjeta:hover { border-color: var(--rosa); }
    h2::first-letter { text-transform: uppercase; }
    .ocupacion, a .suave { grid-column: 1 / -1; }
    .ocupacion { display: flex; height: 10px; overflow: hidden; border-radius: 5px; background: #e6e7ef; }
    .ocupacion i { background: var(--verde); }
    .ocupacion .debe { background: #e0951f; }
  `
})
export class ListaViajes {
  private readonly api = inject(ViajesApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly op = new Operacion();
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly viajes = signal<ResumenViaje[]>([]);
  protected readonly cargado = signal(false);
  protected readonly pasados = signal(false);
  protected readonly creando = signal(false);
  protected readonly faltaPago = signal(false);
  protected readonly visibles = computed(() => {
    const dia = hoy();
    const lista = this.viajes().filter((v) => v.date < dia === this.pasados());
    return lista.sort((a, b) => a.date.localeCompare(b.date) * (this.pasados() ? -1 : 1));
  });

  constructor() {
    if (this.auth.esAdmin()) {
      inject(DatosPagoApi).ver().subscribe({ next: (d) => this.faltaPago.set(!tieneMedios(d)), error: () => this.faltaPago.set(false) });
    }
    this.op.hacer(this.api.listar(), (v) => {
      this.viajes.set(v);
      this.cargado.set(true);
    });
  }

  protected abrir(id: string): void {
    void this.router.navigate(['/panel/viajes', id]);
  }
}
