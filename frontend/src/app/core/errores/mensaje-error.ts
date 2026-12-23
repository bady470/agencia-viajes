import { HttpErrorResponse } from '@angular/common/http';

/** El motivo que responde el backend (Problem Details) o, si no contesto, que revisar. */
export function mensajeError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0 || error.status >= 500) {
      return 'No hay conexión con el servidor. Revisa el internet e intenta de nuevo.';
    }
    if (error.status === 429) {
      return 'Hiciste muchos intentos seguidos. Espera un minuto e intenta de nuevo.';
    }
    if (error.status === 403) {
      return 'No tienes permiso para hacer esto.';
    }
    if (error.status === 400) {
      return 'Falta un dato o está mal escrito. Revisa el formulario.';
    }
    if (typeof error.error?.detail === 'string') {
      return error.error.detail;
    }
  }
  return 'No se pudo completar. Intenta de nuevo.';
}
