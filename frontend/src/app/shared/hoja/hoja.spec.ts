import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { Hoja } from './hoja';

@Component({ imports: [Hoja], template: `<app-hoja titulo="Prueba" (cerrar)="cerrada.set(true)"><form [class.ng-dirty]="escrito()"></form><p>Texto</p></app-hoja>` })
class Anfitrion {
  readonly cerrada = signal(false);
  readonly escrito = signal(false);
}

describe('ventana', () => {
  async function abrir() {
    HTMLDialogElement.prototype.showModal ??= () => undefined;
    const f = TestBed.createComponent(Anfitrion);
    await f.whenStable();
    const dialogo = (f.nativeElement as HTMLElement).querySelector('dialog')!;
    dialogo.getBoundingClientRect = () => new DOMRect(100, 100, 200, 200);
    const tocar = (x: number, y: number, en: Element = dialogo) => {
      for (const tipo of ['pointerdown', 'click']) {
        en.dispatchEvent(new MouseEvent(tipo, { clientX: x, clientY: y, bubbles: true }));
      }
    };
    return { f, dialogo, tocar };
  }

  it('se cierra al tocar afuera, no adentro', async () => {
    const { f, dialogo, tocar } = await abrir();
    tocar(105, 105);
    tocar(150, 150, dialogo.querySelector('p')!);
    expect(f.componentInstance.cerrada()).toBe(false);
    tocar(20, 20);
    expect(f.componentInstance.cerrada()).toBe(true);
  });

  it('no pierde lo que ya se escribio', async () => {
    const { f, tocar } = await abrir();
    f.componentInstance.escrito.set(true);
    await f.whenStable();
    tocar(20, 20);
    expect(f.componentInstance.cerrada()).toBe(false);
  });
});
