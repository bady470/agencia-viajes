import { Component, input, linkedSignal } from '@angular/core';

import { Icono } from '../icono/icono';
import { recuadroConContenido } from './recorte';

/** El QR para pagar. Suele ser una captura del celular: se le quita el espacio vacio para que se vea grande. */
@Component({
  selector: 'app-qr',
  imports: [Icono],
  template: `
    <img [src]="imagen()" alt="Código QR para pagar" (load)="recortar($any($event.target))">
    @if (descargable()) { <a class="enlace" [href]="url()" download="qr-viajes-marta-cotera"><app-icono nombre="qr" />Guardar el QR</a> }
  `,
  styles: `
    :host { display: grid; justify-items: center; gap: 4px; }
    img { max-width: 100%; max-height: min(340px, 48dvh); padding: 12px; border: 1px solid var(--borde); border-radius: 12px; background: #fff; }
  `
})
export class Qr {
  readonly url = input.required<string>();
  readonly descargable = input(false);
  protected readonly imagen = linkedSignal(() => this.url());

  protected recortar(img: HTMLImageElement): void {
    if (this.imagen() !== this.url()) {
      return;
    }
    const lienzo = document.createElement('canvas');
    lienzo.width = img.naturalWidth;
    lienzo.height = img.naturalHeight;
    const pincel = lienzo.getContext('2d', { willReadFrequently: true });
    if (!pincel) {
      return;
    }
    pincel.drawImage(img, 0, 0);
    const r = recuadroConContenido(pincel.getImageData(0, 0, lienzo.width, lienzo.height));
    if (!r) {
      return;
    }
    lienzo.width = r.ancho;
    lienzo.height = r.alto;
    pincel.drawImage(img, -r.x, -r.y);
    this.imagen.set(lienzo.toDataURL('image/png'));
  }
}
