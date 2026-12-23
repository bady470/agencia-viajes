import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { routes } from './app.routes';
import { AuthService, Sesion } from './core/auth/auth.service';

describe('rutas del panel', () => {
  async function abrir(ruta: string, sesion: Partial<Sesion> | null): Promise<string> {
    TestBed.configureTestingModule({ providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()] });
    TestBed.inject(AuthService).sesion.set(
      sesion && { token: 't', name: 'Ana', expiresAt: '2099-01-01T00:00:00Z', role: 'ASSISTANT', mustChangePassword: false, ...sesion }
    );
    await RouterTestingHarness.create(ruta);
    return TestBed.inject(Router).url;
  }

  it('/panel lleva a los viajes', async () => {
    expect(await abrir('/panel', { role: 'ADMIN' })).toBe('/panel/viajes');
  });

  it('sin sesion pide entrar', async () => {
    expect(await abrir('/panel/viajes', null)).toBe('/panel/ingreso');
  });

  it('un ayudante no abre las cuentas y la administradora si', async () => {
    expect(await abrir('/panel/cuentas', {})).toBe('/panel/viajes');
    TestBed.resetTestingModule();
    expect(await abrir('/panel/cuentas', { role: 'ADMIN' })).toBe('/panel/cuentas');
  });

  it('con la clave temporal solo puede cambiarla', async () => {
    expect(await abrir('/panel/viajes', { mustChangePassword: true })).toBe('/panel/clave');
  });
});
