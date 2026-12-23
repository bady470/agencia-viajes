import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { DetalleViaje } from './detalle';

const reserva = (id: string, seat: number, bookingCode: string) => ({
  id, seat, bookingCode, name: 'Ana', document: '', phone: '', boardingPoint: '', fare: 100000, expiresAt: null, payment: null
});

describe('DetalleViaje', () => {
  async function pantalla() {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()] });
    const f = TestBed.createComponent(DetalleViaje);
    f.componentRef.setInput('id', 't1');
    f.detectChanges();
    TestBed.inject(HttpTestingController).expectOne('/api/v1/trips/t1').flush({
      trip: { id: 't1', date: '2026-12-27', time: null, origin: '', destination: 'Las Flores', seatCount: 8, fare: 100000, seatsSold: 2, seatsPaid: 0 },
      reservations: [reserva('a', 1, 'VM-A'), reserva('b', 2, 'VM-A')]
    });
    await f.whenStable();
    const el = f.nativeElement as HTMLElement;
    const tocar = async (n: number) => {
      el.querySelector<HTMLButtonElement>(`app-bus button[aria-label^="Puesto ${n},"]`)!.click();
      await f.whenStable();
    };
    const escogidos = () => [...el.querySelectorAll('app-bus [aria-pressed="true"]')].map((b) => b.textContent);
    return { el, tocar, escogidos };
  }

  it('escoge varios puestos libres y no los mezcla con los reservados', async () => {
    const { el, tocar, escogidos } = await pantalla();
    await tocar(5);
    await tocar(6);
    expect(escogidos()).toEqual(['5', '6']);
    expect(el.textContent).toContain('Reservar por $200.000');
    await tocar(1);
    expect(escogidos()).toEqual(['1']);
    expect(el.textContent).toContain('Incluir el resto de la reserva: puesto 2');
  });

  it('a un ayudante no le ofrece liberar ni cambiar el viaje', async () => {
    const { el, tocar } = await pantalla();
    await tocar(1);
    const botones = [...el.querySelectorAll('button')].map((b) => b.textContent?.trim());
    expect(botones.some((b) => b?.startsWith('Marcar pagado'))).toBe(true);
    expect(botones).not.toContain('Liberar');
    expect(botones).not.toContain('Cambiar');
  });
});
