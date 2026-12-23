import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { DatosPagoApi, tieneMedios } from '../../shared/datos-pago.api';
import { fechaCorta, fechaLarga, hora, hoy, pesos } from '../../shared/formato';
import { Hoja } from '../../shared/hoja/hoja';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { enlaceWhatsapp } from '../../shared/whatsapp';
import { Encomienda, EncomiendasApi } from '../encomiendas/data/encomiendas.api';
import { MedioPago, PagoRecibido, ReservaPorCobrar, ResumenViaje, ViajesApi } from '../viajes/data/viajes.api';

/** Lo que hay que atender hoy: a quien cobrarle y que bus sale. */
@Component({
  selector: 'app-inicio-panel',
  imports: [DatePipe, FormsModule, Hoja, Icono, RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss'
})
export class InicioPanel {
  private readonly api = inject(ViajesApi);
  private readonly encomiendasApi = inject(EncomiendasApi);
  protected readonly auth = inject(AuthService);
  protected readonly op = new Operacion();
  protected readonly fechaCorta = fechaCorta;
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly dia = hoy();

  protected readonly cargado = signal(false);
  protected readonly faltaPago = signal(false);
  protected readonly buscar = signal('');
  protected readonly cobrando = signal<ReservaPorCobrar | null>(null);
  protected readonly porCobrar = signal<ReservaPorCobrar[]>([]);
  private readonly viajes = signal<ResumenViaje[]>([]);
  private readonly encomiendas = signal<Encomienda[]>([]);
  private readonly pagos = signal<PagoRecibido[]>([]);

  protected readonly proximos = computed(() =>
    this.viajes()
      .filter((v) => v.date >= this.dia)
      .sort((a, b) => (a.date + (a.time ?? '')).localeCompare(b.date + (b.time ?? '')))
      .slice(0, 3)
  );
  protected readonly encontradas = computed(() => {
    const texto = simple(this.buscar());
    return this.porCobrar().filter((r) => simple(`${r.code} ${r.name} ${r.phone}`).includes(texto));
  });
  protected readonly deuda = computed(() => this.porCobrar().reduce((s, r) => s + r.total, 0));
  protected readonly sinEntregar = computed(() => this.encomiendas().filter((e) => e.status !== 'DELIVERED').length);
  protected readonly recibidoHoy = computed(
    () =>
      this.pagos().filter((p) => !p.released && hoy(new Date(p.paidAt)) === this.dia).reduce((s, p) => s + p.amount, 0) +
      this.encomiendas().filter((e) => e.paidAt && hoy(new Date(e.paidAt)) === this.dia).reduce((s, e) => s + e.price, 0)
  );

  constructor() {
    if (this.auth.esAdmin()) {
      inject(DatosPagoApi).ver().subscribe({ next: (d) => this.faltaPago.set(!tieneMedios(d)), error: () => this.faltaPago.set(false) });
    }
    this.cargar();
  }

  protected abrirCobro(r: ReservaPorCobrar): void {
    this.op.error.set('');
    this.cobrando.set(r);
  }

  protected cobrar(r: ReservaPorCobrar, medio: MedioPago): void {
    this.op.hacer(this.api.pagar(r.tripId, r.reservationIds, medio), () => {
      this.cobrando.set(null);
      this.cargar();
    });
  }

  protected puestos(r: ReservaPorCobrar): string {
    return (r.seats.length === 1 ? 'Puesto ' : 'Puestos ') + r.seats.join(', ');
  }

  protected recordar(r: ReservaPorCobrar): string {
    return enlaceWhatsapp(
      r.phone,
      `Hola ${r.name}, tienes pendiente el pago de ${pesos(r.total)} por tu viaje a ${r.destination} del ${fechaLarga(r.date)}. Puedes pagar aquí: ${location.origin}/reserva/${r.code}`
    );
  }

  private cargar(): void {
    this.op.hacer(
      forkJoin([
        this.api.listar(),
        this.api.porCobrar(),
        this.encomiendasApi.listar(),
        this.auth.esAdmin() ? this.api.pagos() : of([])
      ]),
      ([viajes, porCobrar, encomiendas, pagos]) => {
        this.viajes.set(viajes);
        this.porCobrar.set(porCobrar);
        this.encomiendas.set(encomiendas);
        this.pagos.set(pagos);
        this.cargado.set(true);
      }
    );
  }
}

/** Sin tildes ni mayusculas, para que "jose" encuentre a "José". */
function simple(texto: string): string {
  return texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
}
