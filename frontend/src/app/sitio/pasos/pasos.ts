import { Component, input } from '@angular/core';

import { Icono } from '../../shared/icono/icono';

/** En que va la compra. */
@Component({
  selector: 'app-pasos',
  imports: [Icono],
  template: `
    <ol>
      @for (p of pasos; track p; let i = $index) {
        <li [class.hecho]="i + 1 < actual()" [attr.aria-current]="i + 1 === actual() ? 'step' : null">
          <i>@if (i + 1 < actual()) { <app-icono nombre="listo" [lado]="16" /> } @else { {{ i + 1 }} }</i>{{ p }}
        </li>
      }
    </ol>
  `,
  styles: `
    ol { display: flex; margin: 0; padding: 0; list-style: none; }
    li { position: relative; display: grid; justify-items: center; gap: 4px; flex: 1; color: var(--suave); font-size: .9rem; font-weight: 600; }
    li + li::before { content: ''; position: absolute; top: 15px; right: calc(50% + 20px); left: calc(-50% + 20px); height: 3px; border-radius: 2px; background: var(--borde); }
    i { display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; background: var(--borde); color: var(--texto); font-style: normal; }
    [aria-current] { color: var(--azul); }
    [aria-current] i { background: var(--azul); color: #fff; }
    .hecho i { background: var(--verde); color: #fff; }
    li.hecho + li::before { background: var(--verde); }
  `
})
export class Pasos {
  readonly actual = input.required<number>();
  protected readonly pasos = ['Puestos', 'Pasajeros', 'Pago'];
}
