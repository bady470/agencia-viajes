import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';

import { Hoja } from '../../shared/hoja/hoja';
import { Icono } from '../../shared/icono/icono';
import { Operacion } from '../../shared/operacion';
import { Usuario, UsuariosApi } from './data/usuarios.api';

@Component({
  selector: 'app-usuarios',
  imports: [FormsModule, Hoja, Icono],
  template: `
    <div class="pila">
      <div class="cabecera">
        <h1>Usuarios</h1>
        <button type="button" class="boton" (click)="abrir()"><app-icono nombre="mas" />Nuevo ayudante</button>
      </div>
      <p class="suave">Un ayudante reserva puestos, registra encomiendas y marca pagos. No puede quitar pagos, liberar puestos, cambiar viajes ni ver los ingresos.</p>
      @if (aviso()) { <p class="listo" role="status">{{ aviso() }}</p> }
      @if (op.error() && !creando()) { <p class="error" role="alert">{{ op.error() }}</p> }
      <div class="rejilla">
      @for (u of usuarios(); track u.id) {
        <article class="tarjeta pila junta">
          <div class="cabecera">
            <div class="persona"><b aria-hidden="true">{{ u.name.charAt(0) }}</b><div><h2>{{ u.name }}</h2>@if (u.role === 'ASSISTANT') { <p class="suave">{{ u.username }}</p> }</div></div>
            <span class="etiqueta" [class.bien]="u.active && !u.mustChangePassword" [class.ojo]="!u.active || u.mustChangePassword">{{ u.role === 'ADMIN' ? 'Administradora' : !u.active ? 'Desactivado' : u.mustChangePassword ? 'Falta que entre' : 'Ayudante' }}</span>
          </div>
          @if (u.role === 'ASSISTANT') {
            <div class="acciones">
              @if (u.active) { <button type="button" class="boton claro" [disabled]="op.ocupada()" (click)="aplicar(api.enviarClave(u.id), 'Enviamos una clave nueva a ' + u.username)"><app-icono nombre="correo" />Enviar clave nueva</button> }
              <button type="button" class="boton claro" [disabled]="op.ocupada()" (click)="aplicar(api.activar(u.id, !u.active), u.name + (u.active ? ' ya no puede entrar' : ' puede entrar de nuevo'))">{{ u.active ? 'Desactivar' : 'Activar' }}</button>
            </div>
          }
        </article>
      }
      </div>
    </div>
    @if (creando()) {
      <app-hoja titulo="Nuevo ayudante" (cerrar)="creando.set(false)">
        <form class="pila" (ngSubmit)="crear()">
          <label class="campo">Nombre<input name="nombre" [(ngModel)]="nombre" maxlength="120" autocomplete="off" required></label>
          <label class="campo">Correo<input name="correo" type="email" [(ngModel)]="correo" maxlength="120" autocomplete="off" required><small>Ahí le llega la clave y la dirección para entrar</small></label>
          @if (op.error()) { <p class="error" role="alert">{{ op.error() }}</p> }
          <button class="boton ancho" [disabled]="op.ocupada()">{{ op.ocupada() ? 'Enviando el correo…' : 'Crear y enviar el correo' }}</button>
        </form>
      </app-hoja>
    }
  `,
  styles: `
    article { align-content: start; }
    .persona { display: flex; align-items: center; gap: 12px; min-width: 0; overflow-wrap: anywhere; }
    b { display: grid; flex: none; place-items: center; width: 44px; height: 44px; border-radius: 50%; background: var(--azul); color: #fff; font: 700 1.4rem/1 var(--titulos); text-transform: uppercase; }
  `
})
export class Usuarios {
  protected readonly api = inject(UsuariosApi);
  protected readonly op = new Operacion();
  protected readonly usuarios = signal<Usuario[]>([]);
  protected readonly creando = signal(false);
  protected readonly aviso = signal('');
  protected nombre = '';
  protected correo = '';

  constructor() {
    this.op.hacer(this.api.listar(), (u) => this.usuarios.set(u));
  }

  protected abrir(): void {
    this.nombre = this.correo = '';
    this.op.error.set('');
    this.creando.set(true);
  }

  protected crear(): void {
    this.op.hacer(this.api.crear(this.nombre, this.correo), (u) => {
      this.usuarios.update((lista) => [...lista, u]);
      this.creando.set(false);
      this.aviso.set(`Enviamos los datos de ingreso a ${u.username}`);
    });
  }

  protected aplicar(peticion: Observable<Usuario>, aviso: string): void {
    this.aviso.set('');
    this.op.hacer(peticion, (nuevo) => {
      this.usuarios.update((lista) => lista.map((u) => (u.id === nuevo.id ? nuevo : u)));
      this.aviso.set(aviso);
    });
  }
}
