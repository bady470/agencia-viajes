import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AuthService } from '../../../core/auth/auth.service';
import { Bus, Puesto } from '../../../shared/bus/bus';
import { fechaLarga, hora, pesos } from '../../../shared/formato';
import { Hoja } from '../../../shared/hoja/hoja';
import { Icono } from '../../../shared/icono/icono';
import { Operacion } from '../../../shared/operacion';
import { enlaceWhatsapp } from '../../../shared/whatsapp';
import { MedioPago, Reserva, Viaje, ViajesApi } from '../data/viajes.api';
import { FormularioViaje } from '../formulario/formulario';
import { Pasajeros } from '../pasajeros/pasajeros';

type Ventana = 'viaje' | 'reservar' | 'datos' | 'cobrar' | 'quitar-pago' | 'liberar' | 'borrar';

@Component({
  selector: 'app-detalle-viaje',
  imports: [Bus, DatePipe, FormularioViaje, Hoja, Icono, Pasajeros, RouterLink],
  templateUrl: './detalle.html',
  styleUrl: './detalle.scss'
})
export class DetalleViaje implements OnInit {
  readonly id = input.required<string>();
  private readonly api = inject(ViajesApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly op = new Operacion();
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;

  protected readonly viaje = signal<Viaje | null>(null);
  protected readonly vista = signal<'puestos' | 'pasajeros'>('puestos');
  protected readonly ventana = signal<Ventana | null>(null);
  protected readonly escogidos = signal<number[]>([]);

  protected readonly puestos = computed<Puesto[]>(() => {
    const v = this.viaje();
    const reservas = new Map(v?.reservations.map((r) => [r.seat, r]));
    return Array.from({ length: v?.trip.seatCount ?? 0 }, (_, i) => {
      const r = reservas.get(i + 1);
      return r
        ? { numero: i + 1, estado: r.payment ? 'pagado' : 'por-pagar', detalle: `${r.payment ? 'pagado' : 'por pagar'}, ${r.name}` }
        : { numero: i + 1, estado: 'libre' };
    });
  });
  /** Las reservas de los puestos escogidos; vacio si lo escogido son puestos libres. */
  protected readonly seleccion = computed(() =>
    (this.viaje()?.reservations ?? []).filter((r) => this.escogidos().includes(r.seat))
  );
  protected readonly porPagar = computed(() => this.seleccion().filter((r) => !r.payment));
  protected readonly pagadas = computed(() => this.seleccion().filter((r) => r.payment));
  /** Los demas puestos que se reservaron junto con el escogido. */
  protected readonly companeros = computed(() => {
    const codigos = new Set(this.seleccion().map((r) => r.bookingCode));
    return (this.viaje()?.reservations ?? []).filter((r) => codigos.has(r.bookingCode) && !this.escogidos().includes(r.seat));
  });
  protected readonly compartir = computed(() => {
    const t = this.viaje()?.trip;
    return t
      ? enlaceWhatsapp('', `Viaje a ${t.destination}, ${fechaLarga(t.date)}. Puesto a ${pesos(t.fare)}. Escoge el tuyo aquí: ${location.origin}/viaje/${t.id}`)
      : '';
  });

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.op.hacer(this.api.ver(this.id()), (v) => this.mostrar(v));
  }

  /** Puestos libres y reservados no se mezclan: lo que se puede hacer con unos no aplica a los otros. */
  protected tocar(n: number): void {
    const lista = this.escogidos();
    const ocupado = (x: number) => this.viaje()!.reservations.some((r) => r.seat === x);
    if (lista.includes(n)) {
      this.escogidos.set(lista.filter((x) => x !== n));
    } else {
      this.escogidos.set([...lista.filter((x) => ocupado(x) === ocupado(n)), n].sort((a, b) => a - b));
    }
    this.op.error.set('');
  }

  protected escogerReserva(): void {
    this.escogidos.update((lista) => [...lista, ...this.companeros().map((r) => r.seat)].sort((a, b) => a - b));
  }

  protected verEnElBus(r: Reserva): void {
    this.escogidos.set([r.seat]);
    this.vista.set('puestos');
  }

  protected abrir(ventana: Ventana): void {
    this.op.error.set('');
    this.ventana.set(ventana);
  }

  protected mostrar(v: Viaje): void {
    this.viaje.set(v);
    this.ventana.set(null);
    this.escogidos.set([]);
  }

  protected cobrar(medio: MedioPago): void {
    this.aplicar(this.api.pagar(this.id(), ids(this.porPagar()), medio));
  }

  protected quitarPago(): void {
    this.aplicar(this.api.quitarPago(this.id(), ids(this.pagadas())));
  }

  protected liberar(): void {
    this.aplicar(this.api.liberar(this.id(), ids(this.seleccion())));
  }

  protected borrar(): void {
    this.op.hacer(this.api.borrar(this.id()), () => void this.router.navigateByUrl('/panel/viajes'));
  }

  protected total(reservas: Reserva[]): string {
    return pesos(reservas.reduce((suma, r) => suma + r.fare, 0));
  }

  protected numeros(reservas: Reserva[]): string {
    return (reservas.length === 1 ? 'puesto ' : 'puestos ') + reservas.map((r) => r.seat).join(', ');
  }

  protected mensaje(r: Reserva): string {
    const t = this.viaje()!.trip;
    const grupo = this.viaje()!.reservations.filter((x) => x.bookingCode === r.bookingCode);
    const deuda = grupo.filter((x) => !x.payment);
    const estado = deuda.length ? `Está pendiente el pago de ${this.total(deuda)}.` : 'Ya está pagado.';
    return enlaceWhatsapp(
      r.phone,
      `Hola ${r.name}, tu viaje a ${t.destination} es el ${fechaLarga(t.date)}${t.time ? ' a las ' + hora(t.time) : ''}, ${this.numeros(grupo)}. ${estado} Consulta tu reserva: ${location.origin}/reserva/${r.bookingCode}`
    );
  }

  protected imprimir(): void {
    window.print();
  }

  private aplicar(peticion: Observable<Viaje>): void {
    this.op.hacer(peticion, (v) => this.mostrar(v));
  }
}

function ids(reservas: Reserva[]): string[] {
  return reservas.map((r) => r.id);
}
