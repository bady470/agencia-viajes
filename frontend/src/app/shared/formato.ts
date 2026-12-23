const PESOS = new Intl.NumberFormat('es-CO', { maximumFractionDigits: 0 });

export function pesos(valor: number): string {
  return '$' + PESOS.format(valor);
}

/** '2026-12-27' como "domingo, 27 de diciembre", sin que la zona horaria la corra un dia. */
export function fechaLarga(fecha: string): string {
  return comoFecha(fecha).toLocaleDateString('es-CO', { weekday: 'long', day: 'numeric', month: 'long' });
}

export function fechaCorta(fecha: string): string {
  return comoFecha(fecha).toLocaleDateString('es-CO', { weekday: 'short', day: 'numeric', month: 'short' });
}

export function diaSemana(fecha: string): string {
  return comoFecha(fecha).toLocaleDateString('es-CO', { weekday: 'long' });
}

/** El mes en tres letras. */
export function mes(fecha: string): string {
  return comoFecha(fecha).toLocaleDateString('es-CO', { month: 'short' }).replace('.', '');
}

export function hora(valor: string | null): string {
  if (!valor) {
    return '';
  }
  const [h, m] = valor.split(':').map(Number);
  return `${h % 12 || 12}:${String(m).padStart(2, '0')} ${h < 12 ? 'a. m.' : 'p. m.'}`;
}

export function hoy(ahora = new Date()): string {
  const dos = (n: number) => String(n).padStart(2, '0');
  return `${ahora.getFullYear()}-${dos(ahora.getMonth() + 1)}-${dos(ahora.getDate())}`;
}

function comoFecha(fecha: string): Date {
  const [anio, mes, dia] = fecha.split('-').map(Number);
  return new Date(anio, mes - 1, dia);
}
