import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-marco-sitio',
  imports: [RouterLink, RouterOutlet],
  template: `
    <header><a routerLink="/"><img src="icono.svg" alt="" width="40" height="40">Viajes Marta Cotera</a></header>
    <main><router-outlet /></main>
    <footer><a routerLink="/panel">Ingreso del equipo</a></footer>
  `,
  styles: `
    :host { display: flex; flex-direction: column; min-height: 100dvh; }
    header { background: #fff; border-bottom: 1px solid var(--borde); }
    header a { display: flex; align-items: center; gap: 10px; max-width: 760px; margin: auto; padding: 10px 16px; color: var(--rosa); font-size: 1.15rem; font-weight: 700; text-decoration: none; }
    main { flex: 1; width: 100%; max-width: 760px; margin: auto; padding: 20px 16px 32px; }
    footer { padding: 16px; text-align: center; }
    footer a { display: inline-block; padding: 12px; color: var(--suave); font-size: .9rem; }
  `
})
export class MarcoSitio {}
