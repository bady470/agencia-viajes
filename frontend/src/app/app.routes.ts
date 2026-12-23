import { Routes } from '@angular/router';

import { adminGuard, panelGuard, sesionGuard } from './core/auth/auth.guard';

/** Lo publico es para los clientes; todo lo de /panel exige sesion. */
export const routes: Routes = [
  {
    path: 'panel',
    title: 'Panel · Viajes Marta Cotera',
    children: [
      { path: 'ingreso', loadComponent: () => import('./panel/ingreso/ingreso').then((m) => m.Ingreso) },
      { path: 'clave', canActivate: [sesionGuard], loadComponent: () => import('./panel/clave/clave').then((m) => m.Clave) },
      {
        path: '',
        canActivate: [panelGuard],
        loadComponent: () => import('./panel/marco/marco').then((m) => m.Marco),
        children: [
          // Va de primera: el grupo de la administradora, mas abajo, tambien coincide con la ruta vacia.
          { path: '', pathMatch: 'full', redirectTo: 'inicio' },
          { path: 'inicio', loadComponent: () => import('./panel/inicio/inicio').then((m) => m.InicioPanel) },
          { path: 'viajes', loadComponent: () => import('./panel/viajes/lista/lista').then((m) => m.ListaViajes) },
          { path: 'viajes/:id', loadComponent: () => import('./panel/viajes/detalle/detalle').then((m) => m.DetalleViaje) },
          { path: 'encomiendas', loadComponent: () => import('./panel/encomiendas/encomiendas').then((m) => m.Encomiendas) },
          { path: 'mas', loadComponent: () => import('./panel/mas/mas').then((m) => m.Mas) },
          {
            path: '',
            canActivateChild: [adminGuard],
            children: [
              { path: 'cuentas', loadComponent: () => import('./panel/cuentas/cuentas').then((m) => m.Cuentas) },
              { path: 'pagos', loadComponent: () => import('./panel/pagos/pagos').then((m) => m.Pagos) },
              { path: 'recogidas', loadComponent: () => import('./panel/recogidas/recogidas').then((m) => m.Recogidas) },
              { path: 'usuarios', loadComponent: () => import('./panel/usuarios/usuarios').then((m) => m.Usuarios) }
            ]
          }
        ]
      }
    ]
  },
  {
    path: '',
    title: 'Viajes Marta Cotera',
    loadComponent: () => import('./sitio/marco/marco').then((m) => m.MarcoSitio),
    children: [
      { path: '', pathMatch: 'full', loadComponent: () => import('./sitio/inicio/inicio').then((m) => m.Inicio) },
      { path: 'viaje/:id', loadComponent: () => import('./sitio/reservar/reservar').then((m) => m.Reservar) },
      { path: 'reserva/:codigo', loadComponent: () => import('./sitio/reserva/reserva').then((m) => m.VerReserva) }
    ]
  },
  { path: '**', redirectTo: '' }
];
