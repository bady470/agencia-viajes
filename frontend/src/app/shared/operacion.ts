import { signal } from '@angular/core';
import { Observable } from 'rxjs';

import { mensajeError } from '../core/errores/mensaje-error';

/** Lo que toda pantalla necesita al hablar con el backend: si esta ocupada y que salio mal. */
export class Operacion {
  readonly ocupada = signal(false);
  readonly error = signal('');

  hacer<T>(peticion: Observable<T>, listo: (valor: T) => void): void {
    this.ocupada.set(true);
    this.error.set('');
    peticion.subscribe({
      next: (valor) => {
        this.ocupada.set(false);
        listo(valor);
      },
      error: (e) => {
        this.ocupada.set(false);
        this.error.set(mensajeError(e));
      }
    });
  }
}
