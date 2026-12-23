import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map, tap } from 'rxjs';

export interface ViajeAbierto {
  id: string;
  date: string;
  time: string | null;
  origin: string;
  destination: string;
  fare: number;
  seatCount: number;
  takenSeats: number[];
}

export interface PuntoRecogida {
  id: string;
  name: string;
  detail: string;
}

export interface PuestoPedido {
  seat: number;
  name: string;
  document: string;
  phone: string;
  boardingPoint: string;
}

export interface ReservaCliente {
  code: string;
  status: 'PENDING' | 'PAID' | 'CANCELLED';
  seats: number[];
  total: number;
  expiresAt: string | null;
  boardingPoint: string;
  date: string;
  time: string | null;
  origin: string;
  destination: string;
}

export interface Rastreo {
  trackingCode: string;
  status: 'RECEIVED' | 'IN_TRANSIT' | 'DELIVERED';
  destination: string;
  departureDate: string | null;
  deliveredAt: string | null;
}

const CODIGOS = 'vmc.reservas';

@Injectable({ providedIn: 'root' })
export class SitioApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/public';

  viajes(): Observable<ViajeAbierto[]> {
    return this.http.get<ViajeAbierto[]>(`${this.url}/trips`);
  }

  viaje(id: string): Observable<ViajeAbierto> {
    return this.http.get<ViajeAbierto>(`${this.url}/trips/${id}`);
  }

  recogidas(): Observable<PuntoRecogida[]> {
    return this.http.get<PuntoRecogida[]>(`${this.url}/boarding-points`);
  }

  /** Si el negocio ya tiene correo configurado para mandar la reserva. */
  enviaCorreo(): Observable<boolean> {
    return this.http.get<{ email: boolean }>(`${this.url}/booking-options`).pipe(map((o) => o.email));
  }

  reservar(viaje: string, seats: PuestoPedido[], email: string): Observable<ReservaCliente> {
    return this.http
      .post<ReservaCliente>(`${this.url}/trips/${viaje}/bookings`, { seats, email })
      .pipe(tap((r) => this.recordar(r.code)));
  }

  reserva(codigo: string): Observable<ReservaCliente> {
    return this.http.get<ReservaCliente>(`${this.url}/bookings/${encodeURIComponent(codigo)}`);
  }

  rastrear(guia: string): Observable<Rastreo> {
    return this.http.get<Rastreo>(`${this.url}/parcels/${encodeURIComponent(guia)}`);
  }

  /** Las reservas hechas en este celular, para volver a encontrarlas sin anotar el codigo. */
  misCodigos(): string[] {
    try {
      const codigos: unknown = JSON.parse(localStorage.getItem(CODIGOS) ?? '[]');
      return Array.isArray(codigos) ? codigos.filter((c) => typeof c === 'string') : [];
    } catch {
      return [];
    }
  }

  private recordar(codigo: string): void {
    localStorage.setItem(CODIGOS, JSON.stringify([codigo, ...this.misCodigos()].slice(0, 5)));
  }
}
