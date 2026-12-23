# CLAUDE.md: Viajes Marta Cotera

Viajes en bus y encomiendas en camión. Un solo negocio, una sola base de datos.
Sigue las convenciones de la plataforma marca blanca, recortadas a lo que este tamaño necesita.

## Stack

Java 25, Spring Boot 4.2, PostgreSQL 18, Liquibase (YAML), Angular 22 (signals, componentes standalone), Docker Compose.

## Arquitectura

Hexagonal, un módulo Maven por dominio: `acceso`, `viajes`, `encomiendas`, `cobros`; `bootstrap` los ensambla.

- `infraestructura` → `aplicacion` → `puertos` → `dominio`. El dominio solo usa Java.
- Un módulo no importa nada de otro. `ArquitecturaHexagonalTest` hace fallar la compilación si se rompe.
- Carpetas en español sin tildes; clases en inglés con el rol como sufijo (`UseCase`, `Command`, `Port`, `Adapter`, `Controller`).
- Tablas `tbl_*`, un esquema por módulo. Un changelog ya aplicado no se edita: se agrega otro.
- En YAML, un texto con `:` va entre comillas o en bloque `>-`.
- El contrato de cada módulo está en `src/main/resources/openapi/` y se actualiza junto con el código.
- Los permisos por ruta están solo en `SecurityConfiguration` (bootstrap); el frontend apenas oculta botones.
- Frontend: `sitio/` es lo público, `panel/` lo del equipo, `shared/` lo común. Iconos con `app-icono`; nada de emojis.
- Ramas `feature/*` y `bugfix/*` desde `develop`; Conventional Commits.

## Reglas del negocio

- La plata va en pesos enteros (`long`).
- Un puesto se vende una vez por viaje: lo cuidan el bloqueo del viaje y un índice único.
- La reserva guarda el precio del día; cambiar el del viaje no la afecta.
- No hay abonos: un puesto está libre, por pagar o pagado. Cada pago guarda quién lo recibió.
- Nada con plata se borra: los pagos se anulan y las reservas se cancelan.
- Varios puestos se reservan juntos o no se reserva ninguno; comparten un código (VM-XXXXXXXX).
- La reserva de un cliente vence si no paga en `viajes.plazo-de-pago` (12 h); la que hace el equipo no vence.
- El correo del cliente es opcional, no se guarda y solo sirve para mandarle la reserva. Si falla, la reserva queda.
- Ingresos cuenta solo lo marcado como pagado, en la fecha en que se marcó. Lo pagado de puestos liberados va aparte. Solo lo ve la administradora.
- El rastreo de encomiendas es público y las guías se adivinan: solo dice estado, destino y fechas, nunca personas, contenido ni valor.
- Lo de `/api/v1/public` nunca devuelve nombres, cédulas ni teléfonos de pasajeros.
- Un ayudante no quita pagos, libera puestos, cambia viajes ni ve las cuentas.
- La clave de un ayudante le llega por correo, es temporal y debe cambiarla al entrar.
- La encomienda avanza o retrocede un paso a la vez: recibida, en camión, entregada.
