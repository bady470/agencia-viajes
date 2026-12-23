import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localeEsCo from '@angular/common/locales/es-CO';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { VerReserva } from './reserva';

registerLocaleData(localeEsCo);

describe('VerReserva', () => {
  async function abrir(nequi: string): Promise<HTMLElement> {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(), { provide: LOCALE_ID, useValue: 'es-CO' }]
    });
    const f = TestBed.createComponent(VerReserva);
    f.componentRef.setInput('codigo', 'VM-A');
    f.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http.expectOne('/api/v1/public/bookings/VM-A').flush({
      code: 'VM-A', status: 'PENDING', seats: [1, 2], total: 180000, expiresAt: null, boardingPoint: '', date: '2026-12-24',
      time: null, origin: '', destination: 'Las Flores'
    });
    http.expectOne('/api/v1/public/payment-info').flush({ holder: '', nequi, key: '', whatsapp: '3225252670', qrVersion: null });
    await f.whenStable();
    return f.nativeElement;
  }

  it('ofrece pagar cuando hay a donde', async () => {
    expect((await abrir('3001234567')).querySelector('button.pagar')?.textContent).toContain('Pagar $180.000');
  });

  it('sin datos de pago no habla de comprobantes, invita a preguntar', async () => {
    const el = await abrir('');
    expect(el.querySelector('button.pagar')).toBeNull();
    expect(el.textContent).toContain('Preguntar cómo pagar');
    expect(el.textContent).not.toContain('comprobante');
  });
});
