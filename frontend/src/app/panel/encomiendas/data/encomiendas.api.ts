import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type EstadoEncomienda = 'RECEIVED' | 'IN_TRANSIT' | 'DELIVERED';

export interface DatosEncomienda {
  senderName: string;
  senderPhone: string;
  recipientName: string;
  recipientPhone: string;
  destination: string;
  departureDate: string | null;
  description: string;
  weightKg: number | null;
  price: number;
}

export interface Encomienda extends DatosEncomienda {
  id: string;
  trackingCode: string;
  registeredAt: string;
  status: EstadoEncomienda;
  paid: boolean;
  paidAt: string | null;
  paidTo: string | null;
  deliveredAt: string | null;
}

@Injectable({ providedIn: 'root' })
export class EncomiendasApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/parcels';

  listar(): Observable<Encomienda[]> {
    return this.http.get<Encomienda[]>(this.url);
  }

  registrar(datos: DatosEncomienda, paid: boolean): Observable<Encomienda> {
    return this.http.post<Encomienda>(this.url, { ...datos, paid });
  }

  cambiar(id: string, datos: DatosEncomienda): Observable<Encomienda> {
    return this.http.put<Encomienda>(`${this.url}/${id}`, datos);
  }

  cambiarEstado(id: string, status: EstadoEncomienda): Observable<Encomienda> {
    return this.http.put<Encomienda>(`${this.url}/${id}/status`, { status });
  }

  pagar(id: string): Observable<Encomienda> {
    return this.http.post<Encomienda>(`${this.url}/${id}/payment`, null);
  }

  quitarPago(id: string): Observable<Encomienda> {
    return this.http.delete<Encomienda>(`${this.url}/${id}/payment`);
  }
}
