import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Bus, Puesto } from '../../shared/bus/bus';
import { fechaCorta, hora, pesos } from '../../shared/formato';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { Pasos } from '../pasos/pasos';
import { PuntoRecogida, SitioApi, ViajeAbierto } from '../data/sitio.api';

const MAXIMO = 10;

/** Los dos primeros pasos: escoger los puestos y decir quien viaja. El pago sigue en la pagina de la reserva. */
@Component({
  selector: 'app-reservar',
  imports: [Bus, FormsModule, Icono, Pasos, RouterLink],
  templateUrl: './reservar.html',
  styleUrl: './reservar.scss'
})
export class Reservar implements OnInit {
  readonly id = input.required<string>();
  /** Cuantos viajan, segun el buscador. Llega de la direccion: ahi puede venir cualquier cosa. */
  readonly personas = input(1, { transform: (v: unknown) => Math.min(MAXIMO, Math.max(1, Math.trunc(Number(v)) || 1)) });
  private readonly api = inject(SitioApi);
  private readonly router = inject(Router);
  protected readonly op = new Operacion();
  protected readonly fechaCorta = fechaCorta;
  protected readonly hora = hora;
  protected readonly pesos = pesos;

  protected readonly viaje = signal<ViajeAbierto | null>(null);
  protected readonly recogidas = signal<PuntoRecogida[]>([]);
  protected readonly escogidos = signal<number[]>([]);
  protected readonly paso = signal<'puestos' | 'datos'>('puestos');
  protected readonly aviso = signal('');
  protected pasajeros: { nombre: string; cedula: string }[] = [];
  protected telefono = '';
  protected correo = '';
  protected readonly enviaCorreo = signal(false);
  protected recogida = '';

  protected readonly puestos = computed<Puesto[]>(() => {
    const v = this.viaje();
    return Array.from({ length: v?.seatCount ?? 0 }, (_, i) => ({
      numero: i + 1,
      estado: v!.takenSeats.includes(i + 1) ? 'ocupado' : 'libre'
    }));
  });
  protected readonly total = computed(() => this.escogidos().length * (this.viaje()?.fare ?? 0));

  protected readonly falta = computed(() => {
    const n = this.personas() - this.escogidos().length;
    return n > 0 ? (n === 1 ? 'Te falta 1 puesto.' : `Te faltan ${n} puestos.`) : 'Listo. Si quieres, puedes agregar o cambiar puestos.';
  });

  ngOnInit(): void {
    this.op.hacer(forkJoin([this.api.viaje(this.id()), this.api.recogidas(), this.api.enviaCorreo()]), ([viaje, recogidas, enviaCorreo]) => {
      this.enviaCorreo.set(enviaCorreo);
      this.viaje.set(viaje);
      this.recogidas.set(recogidas);
      if (recogidas.length === 1) {
        this.recogida = recogidas[0].name;
      }
    });
  }

  protected tocar(n: number): void {
    const lista = this.escogidos();
    if (lista.includes(n)) {
      this.escogidos.set(lista.filter((x) => x !== n));
    } else if (lista.length < MAXIMO) {
      this.escogidos.set([...lista, n].sort((a, b) => a - b));
    } else {
      this.aviso.set(`Puedes escoger hasta ${MAXIMO} puestos a la vez.`);
      return;
    }
    this.aviso.set('');
  }

  protected continuar(): void {
    this.pasajeros = this.escogidos().map((_, i) => this.pasajeros[i] ?? { nombre: '', cedula: '' });
    this.op.error.set('');
    this.paso.set('datos');
    window.scrollTo(0, 0);
  }

  protected reservar(): void {
    const puestos = this.escogidos().map((seat, i) => ({
      seat,
      name: this.pasajeros[i].nombre,
      document: this.pasajeros[i].cedula,
      phone: this.telefono,
      boardingPoint: this.recogida
    }));
    this.op.hacer(this.api.reservar(this.id(), puestos, this.correo), (r) =>
      void this.router.navigate(['/reserva', r.code], { replaceUrl: true, state: { pagar: true } })
    );
  }

  /** Vuelve al mapa con los puestos al dia, por si alguien se adelanto. */
  protected otrosPuestos(): void {
    this.op.hacer(this.api.viaje(this.id()), (v) => {
      this.viaje.set(v);
      this.escogidos.update((lista) => lista.filter((n) => !v.takenSeats.includes(n)));
      this.paso.set('puestos');
    });
  }
}
