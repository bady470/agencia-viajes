import { recuadroConContenido } from './recorte';

function imagen(width: number, height: number, pintados: [number, number][]) {
  const data = new Uint8ClampedArray(width * height * 4).fill(255);
  pintados.forEach(([x, y]) => data.set([0, 0, 0, 255], (y * width + x) * 4));
  return { data, width, height };
}

it('encuentra el dibujo dentro del fondo', () => {
  expect(recuadroConContenido(imagen(10, 20, [[3, 8], [6, 12]]))).toEqual({ x: 3, y: 8, ancho: 4, alto: 5 });
});

it('no recorta una imagen vacia', () => {
  expect(recuadroConContenido(imagen(4, 4, []))).toBeNull();
});
