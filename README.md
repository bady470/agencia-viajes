# Viajes Marta Cotera

Reservas de puestos del bus y encomiendas del camión, desde el celular.

- `/`: página de los clientes. Ven los viajes, escogen puestos y punto de recogida, y ven cómo pagar.
- `/panel`: para la administradora y sus ayudantes, con usuario y contraseña.

## Probar en el equipo (sin Docker)

Requiere Java 25, Maven, Node 24 y pnpm.

```powershell
powershell -ExecutionPolicy Bypass -File .\iniciar-local.ps1
```

En otra ventana, dentro de `frontend`:

```powershell
pnpm install
pnpm start
```

Abre http://localhost:4200 (clientes) o http://localhost:4200/panel (equipo). El usuario de prueba está en
`backend/bootstrap/src/test/resources/application-local.yaml`. Los datos quedan en `.viajes-marta-cotera`, en tu
carpeta de usuario. En este modo los correos no salen: se ven en la ventana del backend.

Si `pnpm install` falla con «readStream must be readable», usa `pnpm install --ignore-scripts`.
Deja el proyecto en una ruta corta (por ejemplo `C:\xampp\htdocs\viajes-marta-cotera`): el compilador de estilos no
soporta rutas de más de 260 letras.

## Pruebas

```powershell
cd backend; mvn verify
cd frontend; pnpm test
```

Las del backend levantan su propio PostgreSQL. Si fallan con «Unable to establish loopback connection», define antes
`$env:JAVA_TOOL_OPTIONS = '-Djdk.net.unixdomain.tmpdir=C:\Users\Public'`.

## Publicar

En un servidor con Docker: copia `infra/docker/.env.example` como `.env`, llénalo y corre
`docker compose -f infra/docker/compose.yaml up -d --build`. Queda en `127.0.0.1:8088`; delante debe ir un proxy con
HTTPS (Caddy o nginx), porque viajan claves y cédulas.

Los datos `MAIL_*` sirven para mandar la clave a los ayudantes y la reserva a los clientes. Sin ellos no se pueden crear
ayudantes ni se le pide el correo al cliente. Si la administradora olvida la
suya, por ahora hay que cambiarla en la base de datos.

### Muestra en Render

`render.yaml` crea el servicio y la base en el plan gratis. Sirve para mostrarlo, no para reservas reales: la base se
vence a los 30 días y no tiene copias. En ese plan tampoco salen correos por los puertos 465 y 587; para crear ayudantes
hay que usar un proveedor que acepte el 2525 y llenar `MAIL_*` en Render.

### Copias

Copia de seguridad, que conviene programar a diario:
`docker compose -f infra/docker/compose.yaml exec -T postgres pg_dump -U viajes viajes > copia.sql`
