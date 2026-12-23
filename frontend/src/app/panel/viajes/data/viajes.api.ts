import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type MedioPago = 'CASH' | 'TRANSFER';

export interface DatosViaje {
  date: string;
  time: string | null;
  origin: string;
  destination: string;
  seatCount: number;
  fare: number;
}

export interface ResumenViaje extends DatosViaje {
  id: string;
  seatsSold: number;
  seatsPaid: number;
}

export interface Pasajero {
  name: string;
  document: string;
  phone: string;
  boardingPoint: string;
}

export interface Reserva extends Pasajero {
  id: string;
  bookingCode: string;
  seat: number;
  fare: number;
  expiresAt: string | null;
  payment: { method: MedioPago; paidAt: string; receivedBy: string } | null;
}

export interface Viaje {
  trip: ResumenViaje;
  reservations: Reserva[];
}

export interface CuentaViaje {
  id: string;
  date: string;
  destination: string;
  seatCount: number;
  seatsSold: number;
  received: number;
  pending: number;
  receivedFromReleased: number;
}

/** Una reserva con los puestos que le faltan por pagar. */
export interface ReservaPorCobrar {
  code: string;
  tripId: string;
  date: string;
  destination: string;
  name: string;
  phone: string;
  seats: number[];
  reservationIds: string[];
  total: number;
  expiresAt: string | null;
}

export interface PagoRecibido {
  tripId: string;
  date: string;
  destination: string;
  seat: number;
  name: string;
  amount: number;
  method: MedioPago;
  paidAt: string;
  receivedBy: string;
  released: boolean;
}

@Injectable({ providedIn: 'root' })
export class ViajesApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/trips';

  listar(): Observable<ResumenViaje[]> {
    return this.http.get<ResumenViaje[]>(this.url);
  }

  cuentas(): Observable<CuentaViaje[]> {
    return this.http.get<CuentaViaje[]>(`${this.url}/accounts`);
  }

  porCobrar(): Observable<ReservaPorCobrar[]> {
    return this.http.get<ReservaPorCobrar[]>(`${this.url}/pending-bookings`);
  }

  pagos(): Observable<PagoRecibido[]> {
    return this.http.get<PagoRecibido[]>(`${this.url}/payments`);
  }

  ver(id: string): Observable<Viaje> {
    return this.http.get<Viaje>(`${this.url}/${id}`);
  }

  guardar(datos: DatosViaje, id?: string): Observable<Viaje> {
    return id ? this.http.put<Viaje>(`${this.url}/${id}`, datos) : this.http.post<Viaje>(this.url, datos);
  }

  borrar(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  reservar(id: string, seats: (Pasajero & { seat: number })[]): Observable<Viaje> {
    return this.http.post<Viaje>(`${this.url}/${id}/reservations`, { seats });
  }

  cambiarPasajero(id: string, reserva: string, pasajero: Pasajero): Observable<Viaje> {
    return this.http.put<Viaje>(`${this.url}/${id}/reservations/${reserva}/passenger`, pasajero);
  }

  pagar(id: string, reservationIds: string[], method: MedioPago): Observable<Viaje> {
    return this.http.post<Viaje>(`${this.url}/${id}/payments`, { reservationIds, method });
  }

  quitarPago(id: string, reservationIds: string[]): Observable<Viaje> {
    return this.http.post<Viaje>(`${this.url}/${id}/voided-payments`, { reservationIds });
  }

  liberar(id: string, reservationIds: string[]): Observable<Viaje> {
    return this.http.post<Viaje>(`${this.url}/${id}/released-seats`, { reservationIds });
  }
}
