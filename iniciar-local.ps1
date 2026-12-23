# Levanta el backend en http://localhost:8080 con su propio PostgreSQL, sin Docker.
# En otra ventana: cd frontend; pnpm install; pnpm start
$ErrorActionPreference = 'Stop'
# Java no abre sus sockets internos si la carpeta temporal tiene el nombre abreviado de Windows (HPVICT~1).
$env:JAVA_TOOL_OPTIONS = '-Djdk.net.unixdomain.tmpdir=C:\Users\Public'
Push-Location "$PSScriptRoot\backend"
try {
    mvn -q install -DskipTests
    if ($LASTEXITCODE -ne 0) { throw 'No compilo el backend.' }
    mvn -q -pl :bootstrap spring-boot:test-run '-Dspring-boot.run.main-class=com.martacotera.bootstrap.ArranqueLocal'
    if ($LASTEXITCODE -ne 0) { throw 'El backend se detuvo con un error.' }
} finally {
    Pop-Location
}
