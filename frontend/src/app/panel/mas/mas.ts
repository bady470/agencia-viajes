import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { Icono } from '../../shared/icono/icono';
import { AJUSTES } from '../marco/secciones';

@Component({
  selector: 'app-mas',
  imports: [Icono, RouterLink],
  template: `
    <div class="pila">
      <div><h1>Más opciones</h1><p class="suave">Entraste como {{ auth.sesion()?.name }}</p></div>
      <div class="lista">
        @for (s of ajustes(); track s.ruta) {
          <a [routerLink]="s.ruta"><app-icono [nombre]="s.icono" [lado]="24" /><span><strong>{{ s.nombre }}</strong><small>{{ s.ayuda }}</small></span><app-icono nombre="seguir" /></a>
        }
        <a href="/" target="_blank"><app-icono nombre="calendario" [lado]="24" /><span><strong>Página de clientes</strong><small>Así la ven quienes reservan</small></span><app-icono nombre="seguir" /></a>
      </div>
      <button type="button" class="boton claro" (click)="auth.salir()"><app-icono nombre="salir" />Salir</button>
    </div>
  `,
  styles: `
    .lista { overflow: hidden; background: #fff; border: 1px solid var(--borde); border-radius: 14px; }
    .lista a { display: flex; align-items: center; gap: 14px; padding: 14px 16px; color: inherit; text-decoration: none; }
    .lista a + a { border-top: 1px solid var(--borde); }
    .lista a > app-icono:first-child { color: var(--rosa); }
    span { display: grid; flex: 1; }
    small { color: var(--suave); }
  `
})
export class Mas {
  protected readonly auth = inject(AuthService);
  protected readonly ajustes = computed(() => AJUSTES.filter((s) => !s.soloAdmin || this.auth.esAdmin()));
}
