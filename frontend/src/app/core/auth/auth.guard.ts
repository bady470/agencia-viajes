import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

/** Con la clave temporal no se pasa de la pantalla para cambiarla. */
export const panelGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.vigente()) {
    auth.olvidar();
    return router.createUrlTree(['/panel/ingreso']);
  }
  return auth.sesion()?.mustChangePassword ? router.createUrlTree(['/panel/clave']) : true;
};

export const sesionGuard: CanActivateFn = () =>
  inject(AuthService).vigente() || inject(Router).createUrlTree(['/panel/ingreso']);

export const adminGuard: CanActivateFn = () =>
  inject(AuthService).esAdmin() || inject(Router).createUrlTree(['/panel']);
