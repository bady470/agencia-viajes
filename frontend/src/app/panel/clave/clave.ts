import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { Operacion } from '../../shared/operacion';

/** Sirve para el cambio obligatorio de la clave temporal y para cambiarla cuando uno quiera. */
@Component({
  selector: 'app-clave',
  imports: [FormsModule],
  template: `
    <main class="pila">
      <div>
        <h1>{{ obligatorio ? 'Escoge tu contraseña' : 'Cambiar mi contraseña' }}</h1>
        <p class="suave">{{ obligatorio ? 'La que te llegó por correo es temporal. Escoge una que solo tú sepas.' : 'Se cerrará tu sesión en los demás celulares.' }}</p>
      </div>
      <form class="tarjeta pila" (ngSubmit)="cambiar()">
        <label class="campo">{{ obligatorio ? 'Contraseña temporal' : 'Contraseña actual' }}<input name="actual" type="password" [(ngModel)]="actual" autocomplete="current-password" required></label>
        <label class="campo">Contraseña nueva<input name="nueva" type="password" [(ngModel)]="nueva" autocomplete="new-password" minlength="10" required><small>Mínimo 10 caracteres</small></label>
        <label class="campo">Repite la contraseña nueva<input name="repetida" type="password" [(ngModel)]="repetida" autocomplete="new-password" required></label>
        @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
        <button class="boton ancho" [disabled]="op.ocupada()">Guardar contraseña</button>
        <button type="button" class="boton claro ancho" (click)="cancelar()">{{ obligatorio ? 'Salir' : 'Cancelar' }}</button>
      </form>
    </main>
  `,
  styles: `
    :host { display: block; min-height: 100dvh; padding: clamp(28px, 9dvh, 88px) 16px 32px; background: linear-gradient(var(--azul) 0 340px, var(--fondo) 340px); }
    main { width: min(440px, 100%); margin: 0 auto; }
    h1, .suave { color: #fff; }
    form { padding: 24px; box-shadow: 0 14px 40px rgb(8 10 40 / 20%); }
  `
})
export class Clave {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly op = new Operacion();
  protected readonly obligatorio = this.auth.sesion()?.mustChangePassword ?? false;
  protected actual = '';
  protected nueva = '';
  protected repetida = '';

  protected cambiar(): void {
    if (this.nueva !== this.repetida) {
      this.op.error.set('Las dos contraseñas nuevas no son iguales.');
      return;
    }
    this.op.hacer(this.auth.cambiarClave(this.actual, this.nueva), () => void this.router.navigateByUrl('/panel/inicio'));
  }

  protected cancelar(): void {
    if (this.obligatorio) {
      this.auth.salir();
    } else {
      void this.router.navigateByUrl('/panel/inicio');
    }
  }
}
