import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { Cuentas } from './cuentas';

it('cuenta lo pagado en las fechas escogidas y deja aparte lo liberado', async () => {
  TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()] });
  const f = TestBed.createComponent(Cuentas);
  const http = TestBed.inject(HttpTestingController);
  const ahora = new Date().toISOString();
  const pago = { tripId: 'a', date: '2026-12-24', destination: '', name: 'Ana', method: 'CASH', receivedBy: '', paidAt: ahora, released: false };
  http.expectOne('/api/v1/trips/accounts').flush([
    { id: 'a', date: '2026-12-24', destination: '', seatCount: 40, seatsSold: 3, received: 180000, pending: 90000, receivedFromReleased: 70000 }
  ]);
  http.expectOne('/api/v1/trips/payments').flush([
    { ...pago, seat: 1, amount: 100000 },
    { ...pago, seat: 2, amount: 80000, method: 'TRANSFER', paidAt: '2020-01-01T15:00:00Z' },
    { ...pago, seat: 3, amount: 70000, released: true }
  ]);
  http.expectOne('/api/v1/parcels').flush([
    { id: 'x', paid: true, paidAt: ahora, price: 60000 },
    { id: 'y', paid: false, paidAt: null, price: 50000 }
  ]);
  await f.whenStable();
  const el = f.nativeElement as HTMLElement;
  const recibido = () => el.querySelector('.recibido')?.textContent;
  expect(recibido()).toContain('$160.000');
  expect(el.querySelector('.pendiente')?.textContent).toContain('$140.000');
  expect(el.querySelector('.error')?.textContent).toContain('$70.000');

  [...el.querySelectorAll('button')].find((b) => b.textContent === 'Todo')!.click();
  await f.whenStable();
  expect(recibido()).toContain('$240.000');
});
