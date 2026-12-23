import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { Icono } from '../../shared/icono/icono';
import { AJUSTES, PRINCIPALES } from './secciones';

@Component({
  selector: 'app-marco',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, Icono],
  templateUrl: './marco.html',
  styleUrl: './marco.scss'
})
export class Marco {
  protected readonly auth = inject(AuthService);
  protected readonly principales = computed(() => PRINCIPALES.filter((s) => !s.soloAdmin || this.auth.esAdmin()));
  protected readonly ajustes = computed(() => AJUSTES.filter((s) => !s.soloAdmin || this.auth.esAdmin()));
}
