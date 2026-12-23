import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

export interface Sesion {
  token: string;
  expiresAt: string;
  name: string;
  role: 'ADMIN' | 'ASSISTANT';
  mustChangePassword: boolean;
}

const CLAVE = 'vmc.sesion';

/** La sesion del panel. Lo que se oculta aqui es por comodidad: los permisos los hace cumplir el backend. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  readonly sesion = signal<Sesion | null>(leer());
  readonly esAdmin = computed(() => this.sesion()?.role === 'ADMIN');

  vigente(): boolean {
    const sesion = this.sesion();
    return sesion !== null && Date.parse(sesion.expiresAt) > Date.now();
  }

  entrar(username: string, password: string): Observable<Sesion> {
    return this.http.post<Sesion>('/api/v1/auth/login', { username, password }).pipe(tap((s) => this.guardar(s)));
  }

  cambiarClave(currentPassword: string, newPassword: string): Observable<Sesion> {
    return this.http
      .post<Sesion>('/api/v1/auth/password', { currentPassword, newPassword })
      .pipe(tap((s) => this.guardar(s)));
  }

  salir(): void {
    this.olvidar();
    void this.router.navigateByUrl('/panel/ingreso');
  }

  olvidar(): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
  }

  private guardar(sesion: Sesion): void {
    localStorage.setItem(CLAVE, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }
}

function leer(): Sesion | null {
  try {
    const sesion = JSON.parse(localStorage.getItem(CLAVE) ?? 'null') as Sesion | null;
    return sesion?.role ? sesion : null;
  } catch {
    return null;
  }
}
