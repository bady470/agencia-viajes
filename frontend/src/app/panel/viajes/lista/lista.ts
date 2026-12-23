import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AuthService } from '../../../core/auth/auth.service';
import { diaSemana, hora, hoy, mes, pesos } from '../../../shared/formato';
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
      <div class="pestanas" role="group" aria-label="Qué viajes ver">
        <button type="button" [attr.aria-pressed]="!pasados()" (click)="pasados.set(false)">Próximos</button>
        <button type="button" [attr.aria-pressed]="pasados()" (click)="pasados.set(true)">Anteriores</button>
      </div>
      @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
      <div class="rejilla">
      @for (v of visibles(); track v.id) {
        <a class="tarjeta" [routerLink]="['/panel/viajes', v.id]">
          <time [attr.datetime]="v.date"><strong>{{ v.date.slice(8) }}</strong>{{ mes(v.date) }}</time>
          <div>
            <h2>{{ v.date === dia ? 'Hoy' : diaSemana(v.date) }}{{ v.time ? ', ' + hora(v.time) : '' }}</h2>
            <p>{{ v.origin ? v.origin + ' a ' : '' }}{{ v.destination }}</p>
            <p class="suave">{{ pesos(v.fare) }} el puesto</p>
          </div>
          <app-icono nombre="seguir" [lado]="24" />
          <div class="ocupacion" aria-hidden="true"><i [style.width.%]="(v.seatsPaid * 100) / v.seatCount"></i><i class="debe" [style.width.%]="((v.seatsSold - v.seatsPaid) * 100) / v.seatCount"></i></div>
          <p class="cuentas"><span><b>{{ v.seatCount - v.seatsSold }}</b> libres</span><span class="debe"><b>{{ v.seatsSold - v.seatsPaid }}</b> por pagar</span><span class="paga"><b>{{ v.seatsPaid }}</b> pagados</span></p>
        </a>
      } @empty {
        @if (cargado()) { <p class="vacio"><app-icono nombre="bus" [lado]="28" />{{ pasados() ? 'Todavía no hay viajes anteriores.' : auth.esAdmin() ? 'No hay viajes programados. Crea el primero con «Nuevo viaje».' : 'No hay viajes programados.' }}</p> }
      }
      </div>
    </div>
    @if (creando()) { <app-formulario-viaje (cerrar)="creando.set(false)" (guardado)="abrir($event.trip.id)" /> }
  `,
  styles: `
    .pestanas { width: min(420px, 100%); }
    a.tarjeta { display: grid; grid-template-columns: auto 1fr auto; align-items: center; align-content: start; gap: 14px; color: inherit; text-decoration: none; }
    a.tarjeta:hover { border-color: var(--rosa); }
    time { display: grid; justify-items: center; min-width: 62px; padding: 10px 8px; border-radius: 12px; background: var(--rosa-claro); color: var(--rosa); font-size: .9rem; font-weight: 600; }
    time strong { font: 700 1.9rem/1 var(--titulos); }
    h2::first-letter { text-transform: uppercase; }
    .ocupacion, .cuentas { grid-column: 1 / -1; }
    .cuentas { display: flex; justify-content: space-between; gap: 8px; font-size: .92rem; }
    .cuentas .debe { color: var(--ambar); }
    .cuentas .paga { color: var(--verde); }
  `
})
export class ListaViajes {
  private readonly api = inject(ViajesApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly op = new Operacion();
  protected readonly dia = hoy();
  protected readonly diaSemana = diaSemana;
  protected readonly mes = mes;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly viajes = signal<ResumenViaje[]>([]);
  protected readonly cargado = signal(false);
  protected readonly pasados = signal(false);
  protected readonly creando = signal(this.auth.esAdmin() && inject(ActivatedRoute).snapshot.queryParamMap.has('nuevo'));
  protected readonly visibles = computed(() => {
    const dia = hoy();
    const lista = this.viajes().filter((v) => v.date < dia === this.pasados());
    return lista.sort((a, b) => a.date.localeCompare(b.date) * (this.pasados() ? -1 : 1));
  });

  constructor() {
    this.op.hacer(this.api.listar(), (v) => {
      this.viajes.set(v);
      this.cargado.set(true);
    });
  }

  protected abrir(id: string): void {
    void this.router.navigate(['/panel/viajes', id]);
  }
}
