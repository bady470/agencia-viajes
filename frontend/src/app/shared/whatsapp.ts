/** Enlace que abre WhatsApp con el mensaje escrito. Sin telefono, WhatsApp deja escoger el contacto. */
export function enlaceWhatsapp(telefono: string, mensaje: string): string {
  let numero = telefono.replace(/\D/g, '');
  if (numero.length === 10) {
    numero = '57' + numero;
  }
  return `https://wa.me/${numero}?text=${encodeURIComponent(mensaje)}`;
}
