export interface Recuadro {
  x: number;
  y: number;
  ancho: number;
  alto: number;
}

/** Diferencia de color que todavia cuenta como fondo: el JPG no lo deja parejo. */
const TOLERANCIA = 30;

/** Lo que ocupa el dibujo sin el fondo que lo rodea, que es del color de la esquina. Nulo si todo es fondo. */
export function recuadroConContenido({ data, width, height }: Pick<ImageData, 'data' | 'width' | 'height'>): Recuadro | null {
  let [izquierda, arriba, derecha, abajo] = [width, height, -1, -1];
  for (let y = 0; y < height; y++) {
    for (let x = 0; x < width; x++) {
      const i = (y * width + x) * 4;
      if ([0, 1, 2, 3].some((c) => Math.abs(data[i + c] - data[c]) > TOLERANCIA)) {
        izquierda = Math.min(izquierda, x);
        derecha = Math.max(derecha, x);
        arriba = Math.min(arriba, y);
        abajo = y;
      }
    }
  }
  return derecha < 0 ? null : { x: izquierda, y: arriba, ancho: derecha - izquierda + 1, alto: abajo - arriba + 1 };
}
