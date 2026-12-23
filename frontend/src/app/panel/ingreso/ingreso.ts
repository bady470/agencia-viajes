import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { Operacion } from '../../shared/operacion';

@Component({
  selector: 'app-ingreso',
  imports: [FormsModule, RouterLink],
  template: `
    <main class="pila">
      <img src="icono.svg" alt="" width="64" height="64">
      <div><h1>Ingreso del equipo</h1><p class="suave">Para manejar viajes y encomiendas.</p></div>
      <form class="tarjeta pila" (ngSubmit)="entrar()">
        <label class="campo">Usuario o correo<input name="usuario" [(ngModel)]="usuario" autocomplete="username" autocapitalize="none" required></label>
        <label class="campo">Contraseña<input name="clave" type="password" [(ngModel)]="clave" autocomplete="current-password" required></label>
        @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
        <button class="boton ancho" [disabled]="op.ocupada()">{{ op.ocupada() ? 'Entrando…' : 'Entrar' }}</button>
      </form>
      <a class="enlace" routerLink="/">Soy cliente, quiero reservar</a>
    </main>
  `,
  styles: `
    :host { display: block; min-height: 100dvh; padding: clamp(28px, 9dvh, 88px) 16px 32px; background: linear-gradient(var(--azul) 0 340px, var(--fondo) 340px); }
    main { width: min(420px, 100%); margin: 0 auto; justify-items: center; text-align: center; }
    h1, .suave { color: #fff; }
    form { width: 100%; padding: 24px; text-align: left; box-shadow: 0 14px 40px rgb(8 10 40 / 20%); }
  `
})
export class Ingreso {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly op = new Operacion();
  protected usuario = '';
  protected clave = '';

  protected entrar(): void {
    this.op.hacer(this.auth.entrar(this.usuario, this.clave), () => void this.router.navigateByUrl('/panel/inicio'));
  }
}
