import { fechaLarga, hora, hoy, pesos } from './formato';
import { enlaceWhatsapp } from './whatsapp';

describe('formato', () => {
  it('escribe los pesos con puntos', () => expect(pesos(1180000)).toBe('$1.180.000'));

  it('no corre la fecha un dia', () => {
    expect(fechaLarga('2026-12-27')).toContain('27 de diciembre');
    expect(hoy(new Date(2026, 11, 31, 23, 30))).toBe('2026-12-31');
  });

  it('pasa la hora a 12 horas', () => {
    expect(hora('00:05:00')).toBe('12:05 a. m.');
    expect(hora('18:30')).toBe('6:30 p. m.');
    expect(hora(null)).toBe('');
  });
});

describe('enlaceWhatsapp', () => {
  it('agrega el 57 a un celular colombiano y no lo repite', () => {
    expect(enlaceWhatsapp('300 123 4567', 'Hola')).toBe('https://wa.me/573001234567?text=Hola');
    expect(enlaceWhatsapp('+57 3001234567', 'Hola')).toBe('https://wa.me/573001234567?text=Hola');
  });

  it('protege los simbolos del mensaje', () => {
    expect(enlaceWhatsapp('', 'a & b #1')).toBe('https://wa.me/?text=a%20%26%20b%20%231');
  });
});
