import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Usuario {
  id: string;
  name: string;
  username: string;
  role: 'ADMIN' | 'ASSISTANT';
  active: boolean;
  mustChangePassword: boolean;
}

@Injectable({ providedIn: 'root' })
export class UsuariosApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/users';

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url);
  }

  crear(name: string, email: string): Observable<Usuario> {
    return this.http.post<Usuario>(this.url, { name, email });
  }

  enviarClave(id: string): Observable<Usuario> {
    return this.http.post<Usuario>(`${this.url}/${id}/password-reset`, null);
  }

  activar(id: string, active: boolean): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.url}/${id}/active`, { active });
  }
}
