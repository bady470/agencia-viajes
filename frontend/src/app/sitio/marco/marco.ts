import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { DatosPagoApi } from '../../shared/datos-pago.api';
import { Icono } from '../../shared/icono/icono';
import { enlaceWhatsapp } from '../../shared/whatsapp';

@Component({
  selector: 'app-marco-sitio',
  imports: [Icono, RouterLink, RouterOutlet],
  template: `
    <header class="no-imprimir">
      <div>
        <a class="marca" routerLink="/"><img src="icono.svg" alt="" width="40" height="40">Viajes Marta Cotera</a>
        @if (whatsapp()) { <a class="ayuda" [href]="whatsapp()" target="_blank" rel="noopener"><app-icono nombre="mensaje" /><span>Ayuda</span></a> }
      </div>
    </header>
    <main><router-outlet /></main>
    <footer class="no-imprimir">
      <div>
        <p><strong>Viajes Marta Cotera</strong><br>Viajes en bus y encomiendas a Las Flores, Sucre.</p>
        @if (whatsapp()) { <a [href]="whatsapp()" target="_blank" rel="noopener"><app-icono nombre="mensaje" />WhatsApp {{ numero() }}</a> }
        <a routerLink="/panel"><app-icono nombre="clave" />Ingreso del equipo</a>
      </div>
    </footer>
  `,
  styles: `
    :host { display: flex; flex-direction: column; min-height: 100dvh; }
    header { background: #fff; }
    header div { display: flex; justify-content: space-between; align-items: center; max-width: 1080px; margin: auto; padding: 10px 16px; }
    .marca { display: flex; align-items: center; gap: 10px; color: var(--azul); font: 700 1.45rem/1 var(--titulos); text-decoration: none; }
    .ayuda { display: flex; align-items: center; gap: 6px; min-height: 44px; padding: 0 10px; color: var(--azul); font-weight: 600; text-decoration: none; }
    main { flex: 1; }
    footer { background: var(--azul); color: #fff; }
    footer div { display: flex; flex-wrap: wrap; align-items: center; gap: 8px 32px; max-width: 1080px; margin: auto; padding: 24px 16px; }
    footer p { flex: 1 1 260px; }
    footer a { display: inline-flex; align-items: center; gap: 8px; min-height: 44px; color: #fff; }
  `
})
export class MarcoSitio {
  protected readonly whatsapp = signal('');
  protected readonly numero = signal('');

  constructor() {
    inject(DatosPagoApi).ver().subscribe({
      next: (d) => {
        this.numero.set(d.whatsapp.replace(/(\d{3})(\d{3})(\d{4})/, '$1 $2 $3'));
        this.whatsapp.set(enlaceWhatsapp(d.whatsapp, 'Hola, tengo una pregunta sobre los viajes.'));
      },
      error: () => this.whatsapp.set('')
    });
  }
}
