import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosPago {
  holder: string;
  nequi: string;
  key: string;
  whatsapp: string;
}

export interface DatosPagoPublicos extends DatosPago {
  qrVersion: string | null;
}

/** A donde pagan los clientes. Los lee cualquiera; solo la administradora los cambia. */
@Injectable({ providedIn: 'root' })
export class DatosPagoApi {
  private readonly http = inject(HttpClient);

  ver(): Observable<DatosPagoPublicos> {
    return this.http.get<DatosPagoPublicos>('/api/v1/public/payment-info');
  }

  urlQr(version: string): string {
    return `/api/v1/public/payment-info/qr?v=${version}`;
  }

  cambiar(datos: DatosPago): Observable<DatosPagoPublicos> {
    return this.http.put<DatosPagoPublicos>('/api/v1/payment-info', datos);
  }

  subirQr(imagen: File): Observable<DatosPagoPublicos> {
    return this.http.put<DatosPagoPublicos>('/api/v1/payment-info/qr', imagen, {
      headers: { 'Content-Type': 'application/octet-stream' }
    });
  }

  quitarQr(): Observable<DatosPagoPublicos> {
    return this.http.delete<DatosPagoPublicos>('/api/v1/payment-info/qr');
  }
}

/** Si el cliente tiene a donde pagar: basta con Nequi, llave o QR. */
export function tieneMedios(datos: DatosPagoPublicos | null): boolean {
  return !!(datos?.nequi || datos?.key || datos?.qrVersion);
}
