import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface PuntoRecogida {
  id: string;
  name: string;
  detail: string;
}

@Injectable({ providedIn: 'root' })
export class RecogidasApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/boarding-points';

  listar(): Observable<PuntoRecogida[]> {
    return this.http.get<PuntoRecogida[]>(this.url);
  }

  guardar(datos: { name: string; detail: string }, id?: string): Observable<PuntoRecogida> {
    return id
      ? this.http.put<PuntoRecogida>(`${this.url}/${id}`, datos)
      : this.http.post<PuntoRecogida>(this.url, datos);
  }

  borrar(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
