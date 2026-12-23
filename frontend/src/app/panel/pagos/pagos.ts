import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { DatosPago, DatosPagoApi, DatosPagoPublicos } from '../../shared/datos-pago.api';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { Qr } from '../../shared/qr/qr';

@Component({
  selector: 'app-pagos',
  imports: [FormsModule, Icono, Qr],
  template: `
    <div class="pila">
      <div><h1>Datos de pago</h1><p class="suave">El cliente los ve al reservar. Llena solo los que uses.</p></div>
      @if (cargado()) {
        <div class="dos">
        <form class="tarjeta pila" (ngSubmit)="guardar()">
          <div class="campos">
            <label class="campo">Nequi<input name="nequi" type="tel" [(ngModel)]="datos.nequi" maxlength="15" placeholder="300 123 4567" autocomplete="off"></label>
            <label class="campo">Llave<input name="key" [(ngModel)]="datos.key" maxlength="120" autocapitalize="none" autocomplete="off"></label>
            <label class="campo ancho">A nombre de<input name="holder" [(ngModel)]="datos.holder" maxlength="120" autocomplete="off"><small>Así el cliente confirma que le paga a la persona correcta</small></label>
            <label class="campo ancho">WhatsApp para los comprobantes<input name="whatsapp" type="tel" [(ngModel)]="datos.whatsapp" maxlength="15" autocomplete="off" required></label>
          </div>
          @if (guardado()) { <p class="listo" role="status">Datos guardados</p> }
          @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
          <button class="boton" [disabled]="op.ocupada()">Guardar datos</button>
        </form>
        <section class="tarjeta pila">
          <h2>Código QR</h2>
          @if (qr(); as version) { <app-qr [url]="api.urlQr(version)" /> } @else { <p class="suave">Sube la captura del QR de tu banco o de Nequi.</p> }
          @if (opQr.error()) { <p class="error" role="alert">{{ opQr.error() }}</p> }
          <div class="acciones">
            <label class="boton claro archivo"><app-icono nombre="qr" />{{ qr() ? 'Cambiar el QR' : 'Subir el QR' }}<input type="file" accept="image/png,image/jpeg,image/webp" [disabled]="opQr.ocupada()" (change)="subir($any($event.target))"></label>
            @if (qr()) { <button type="button" class="boton peligro" [disabled]="opQr.ocupada()" (click)="quitar()">Quitar el QR</button> }
          </div>
        </section>
        </div>
      } @else if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
    </div>
  `,
  styles: `
    app-qr { justify-items: start; }
    .archivo { position: relative; cursor: pointer; }
    .archivo input { position: absolute; inset: 0; opacity: 0; cursor: pointer; }
    .archivo:focus-within { outline: 3px solid var(--azul); outline-offset: 2px; }
  `
})
export class Pagos {
  protected readonly api = inject(DatosPagoApi);
  protected readonly op = new Operacion();
  protected readonly opQr = new Operacion();
  protected readonly cargado = signal(false);
  protected readonly guardado = signal(false);
  protected readonly qr = signal<string | null>(null);
  protected datos: DatosPago = { holder: '', nequi: '', key: '', whatsapp: '' };

  constructor() {
    this.op.hacer(this.api.ver(), (d) => {
      this.mostrar(d);
      this.cargado.set(true);
    });
  }

  protected guardar(): void {
    this.guardado.set(false);
    this.op.hacer(this.api.cambiar(this.datos), (d) => {
      this.mostrar(d);
      this.guardado.set(true);
    });
  }

  protected subir(campo: HTMLInputElement): void {
    const imagen = campo.files?.[0];
    campo.value = '';
    if (!imagen) {
      return;
    }
    if (imagen.size > 2 * 1024 * 1024) {
      this.opQr.error.set('La imagen pesa más de 2 MB. Toma una captura más pequeña.');
      return;
    }
    this.opQr.hacer(this.api.subirQr(imagen), (d) => this.qr.set(d.qrVersion));
  }

  protected quitar(): void {
    this.opQr.hacer(this.api.quitarQr(), (d) => this.qr.set(d.qrVersion));
  }

  private mostrar(d: DatosPagoPublicos): void {
    this.datos = { holder: d.holder, nequi: d.nequi, key: d.key, whatsapp: d.whatsapp };
    this.qr.set(d.qrVersion);
  }
}
