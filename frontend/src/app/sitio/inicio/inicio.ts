import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { fechaCorta, fechaLarga, hora, pesos } from '../../shared/formato';
import { Icono, NombreIcono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { PuntoRecogida, Rastreo, SitioApi, ViajeAbierto } from '../data/sitio.api';

type Tarea = 'comprar' | 'reserva' | 'envio';

const MAXIMO = 10;

@Component({
  selector: 'app-inicio',
  imports: [FormsModule, Icono, RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss'
})
export class Inicio {
  private readonly api = inject(SitioApi);
  private readonly router = inject(Router);
  protected readonly op = new Operacion();
  protected readonly opEnvio = new Operacion();
  protected readonly fechaCorta = fechaCorta;
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly maximo = MAXIMO;
  protected readonly tareas: { id: Tarea; nombre: string; icono: NombreIcono }[] = [
    { id: 'comprar', nombre: 'Viajar', icono: 'bus' },
    { id: 'reserva', nombre: 'Mi reserva', icono: 'calendario' },
    { id: 'envio', nombre: 'Mi envío', icono: 'paquete' }
  ];
  protected readonly estados = [
    { id: 'RECEIVED', nombre: 'Recibida' },
    { id: 'IN_TRANSIT', nombre: 'En camino' },
    { id: 'DELIVERED', nombre: 'Entregada' }
  ];

  protected readonly tarea = signal<Tarea>('comprar');
  protected readonly viajes = signal<ViajeAbierto[]>([]);
  protected readonly recogidas = signal<PuntoRecogida[]>([]);
  protected readonly cargado = signal(false);
  protected readonly ruta = signal('');
  protected readonly fecha = signal('');
  protected readonly personas = signal(1);
  protected readonly envio = signal<Rastreo | null>(null);
  protected readonly paso = computed(() => this.estados.findIndex((e) => e.id === this.envio()?.status));

  protected readonly rutas = computed(() => [...new Set(this.viajes().map(ruta))]);
  protected readonly fechas = computed(() => [
    ...new Set(this.viajes().filter((v) => !this.ruta() || ruta(v) === this.ruta()).map((v) => v.date))
  ].sort());
  protected readonly encontrados = computed(() =>
    this.viajes()
      .filter((v) => (!this.ruta() || ruta(v) === this.ruta()) && (!this.fecha() || v.date === this.fecha()))
      .sort((a, b) => (a.date + (a.time ?? '')).localeCompare(b.date + (b.time ?? '')))
  );
  protected readonly codigos = this.api.misCodigos();
  protected codigo = '';
  protected guia = '';

  constructor() {
    this.op.hacer(this.api.viajes(), (v) => {
      this.viajes.set(v);
      this.cargado.set(true);
    });
    this.api.recogidas().subscribe({ next: (r) => this.recogidas.set(r), error: () => this.recogidas.set([]) });
  }

  protected libres(v: ViajeAbierto): number {
    return v.seatCount - v.takenSeats.length;
  }

  protected cambiarRuta(valor: string): void {
    this.ruta.set(valor);
    if (!this.fechas().includes(this.fecha())) {
      this.fecha.set('');
    }
  }

  protected sumar(n: number): void {
    this.personas.update((p) => Math.min(MAXIMO, Math.max(1, p + n)));
  }

  protected consultar(): void {
    void this.router.navigate(['/reserva', this.codigo.trim().toUpperCase()]);
  }

  /** Se puede escribir solo el numero: "12" es la guia MC-0012. */
  protected rastrear(): void {
    const texto = this.guia.trim();
    this.envio.set(null);
    this.opEnvio.hacer(this.api.rastrear(/^\d+$/.test(texto) ? 'MC-' + texto.padStart(4, '0') : texto), (e) => this.envio.set(e));
  }
}

function ruta(v: ViajeAbierto): string {
  return v.origin ? `${v.origin} a ${v.destination}` : v.destination;
}
