import { NombreIcono } from '../../shared/icono/icono';

export interface Seccion {
  ruta: string;
  nombre: string;
  icono: NombreIcono;
  ayuda: string;
  soloAdmin: boolean;
}

/** Lo del dia a dia va siempre a la vista. */
export const PRINCIPALES: Seccion[] = [
  { ruta: '/panel/inicio', nombre: 'Inicio', icono: 'inicio', ayuda: '', soloAdmin: false },
  { ruta: '/panel/viajes', nombre: 'Viajes', icono: 'bus', ayuda: '', soloAdmin: false },
  { ruta: '/panel/encomiendas', nombre: 'Encomiendas', icono: 'paquete', ayuda: '', soloAdmin: false },
  { ruta: '/panel/cuentas', nombre: 'Ingresos', icono: 'cuentas', ayuda: '', soloAdmin: true }
];

/** Lo que se configura una vez; en el celular queda dentro de "Más". */
export const AJUSTES: Seccion[] = [
  { ruta: '/panel/pagos', nombre: 'Datos de pago', icono: 'pago', ayuda: 'Tu Nequi, tu llave y tu QR', soloAdmin: true },
  { ruta: '/panel/recogidas', nombre: 'Puntos de recogida', icono: 'lugar', ayuda: 'Los que escoge el cliente al reservar', soloAdmin: true },
  { ruta: '/panel/usuarios', nombre: 'Usuarios', icono: 'usuarios', ayuda: 'Quién te ayuda en el panel', soloAdmin: true },
  { ruta: '/panel/clave', nombre: 'Mi contraseña', icono: 'clave', ayuda: 'Cámbiala cuando quieras', soloAdmin: false }
];
