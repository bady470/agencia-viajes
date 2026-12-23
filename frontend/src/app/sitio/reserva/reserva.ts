import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { DatosPagoApi, DatosPagoPublicos, tieneMedios } from '../../shared/datos-pago.api';
import { fechaLarga, hora, pesos } from '../../shared/formato';
import { Hoja } from '../../shared/hoja/hoja';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { Qr } from '../../shared/qr/qr';
import { enlaceWhatsapp } from '../../shared/whatsapp';
import { Pasos } from '../pasos/pasos';
import { ReservaCliente, SitioApi } from '../data/sitio.api';

@Component({
  selector: 'app-ver-reserva',
  imports: [DatePipe, Hoja, Icono, Pasos, Qr, RouterLink],
  templateUrl: './reserva.html',
  styleUrl: './reserva.scss'
})
export class VerReserva implements OnInit {
  readonly codigo = input.required<string>();
  private readonly api = inject(SitioApi);
  protected readonly pagos = inject(DatosPagoApi);
  protected readonly op = new Operacion();
  protected readonly fechaLarga = fechaLarga;
  protected readonly hora = hora;
  protected readonly pesos = pesos;
  protected readonly reserva = signal<ReservaCliente | null>(null);
  protected readonly pago = signal<DatosPagoPublicos | null>(null);
  protected readonly copiado = signal('');
  protected readonly pagando = signal(false);
  protected readonly hayMedios = computed(() => tieneMedios(this.pago()));

  protected readonly whatsapp = computed(() => {
    const r = this.reserva();
    const p = this.pago();
    if (!r || !p) {
      return '';
    }
    const texto = {
      PENDING: `Hola, hice la reserva ${r.code} para el ${fechaLarga(r.date)}: ${puestos(r)}, por ${pesos(r.total)}. ${this.hayMedios() ? 'Te envío el comprobante de pago.' : '¿Cómo puedo pagar?'}`,
      PAID: `Hola, tengo una pregunta sobre mi reserva ${r.code} para el ${fechaLarga(r.date)}.`,
      CANCELLED: `Hola, mi reserva ${r.code} para el ${fechaLarga(r.date)} aparece cancelada. ¿Me ayudas?`
    }[r.status];
    return enlaceWhatsapp(p.whatsapp, texto);
  });
  protected readonly puestos = puestos;

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.op.hacer(forkJoin([this.api.reserva(this.codigo()), this.pagos.ver()]), ([reserva, pago]) => {
      this.reserva.set(reserva);
      this.pago.set(pago);
      // Recien reservada, pasa de una vez a pagar.
      if (history.state?.pagar && reserva.status === 'PENDING' && tieneMedios(pago)) {
        history.replaceState({ ...history.state, pagar: false }, '');
        this.pagando.set(true);
      }
    });
  }

  protected imprimir(): void {
    window.print();
  }

  protected copiar(texto: string): void {
    void navigator.clipboard?.writeText(texto).then(() => this.copiado.set(texto));
  }
}

function puestos(r: ReservaCliente): string {
  return (r.seats.length === 1 ? 'puesto ' : 'puestos ') + r.seats.join(', ');
}
