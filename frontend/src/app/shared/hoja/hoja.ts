import { Component, ElementRef, afterNextRender, input, output, viewChild } from '@angular/core';

import { Icono } from '../icono/icono';

/** Ventana sobre la pagina para una tarea corta. El <dialog> del navegador maneja el foco y la tecla Escape. */
@Component({
  selector: 'app-hoja',
  imports: [Icono],
  template: `
    <dialog #dialogo aria-labelledby="hoja-titulo" (cancel)="$event.preventDefault(); cerrar.emit()" (pointerdown)="empezoAfuera = afuera($event)" (click)="tocar($event)">
      <div class="titulo">
        <h2 id="hoja-titulo" tabindex="-1" autofocus>{{ titulo() }}</h2>
        <button type="button" aria-label="Cerrar" (click)="cerrar.emit()"><app-icono nombre="cerrar" /></button>
      </div>
      <ng-content />
    </dialog>
  `,
  styles: `
    dialog { width: min(560px, 100vw); max-width: 100vw; max-height: 92dvh; margin: auto auto 0; padding: 0 16px 16px; border: 0;
      border-radius: 18px 18px 0 0; color: inherit; overflow-y: auto; }
    dialog::backdrop { background: rgb(20 22 50 / 55%); }
    h2:focus { outline: none; }
    .titulo { position: sticky; top: 0; z-index: 1; margin: 0 -16px; padding: 12px 16px; background: #fff; display: flex; justify-content: space-between; align-items: center; gap: 8px; }
    .titulo button { display: grid; place-items: center; width: 44px; height: 44px; border: 0; border-radius: 50%; background: var(--fondo); }
    @media (min-width: 640px) { dialog { margin: auto; border-radius: 18px; } }
  `
})
export class Hoja {
  readonly titulo = input.required<string>();
  readonly cerrar = output<void>();
  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  protected empezoAfuera = false;

  constructor() {
    afterNextRender(() => this.dialogo().nativeElement.showModal());
  }

  /** Tocar afuera cierra, salvo que haya un formulario con algo escrito. */
  protected tocar(e: MouseEvent): void {
    if (this.empezoAfuera && this.afuera(e) && !this.dialogo().nativeElement.querySelector('form.ng-dirty')) {
      this.cerrar.emit();
    }
  }

  /** El fondo oscuro cuenta como parte del dialog: se distingue por la posicion. */
  protected afuera(e: MouseEvent): boolean {
    const dialogo = this.dialogo().nativeElement;
    const r = dialogo.getBoundingClientRect();
    return e.target === dialogo && (e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom);
  }
}
