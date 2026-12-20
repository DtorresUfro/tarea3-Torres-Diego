# tarea3-Torres-Diego

## Validar un préstamo

Con Java 21, inicia la aplicación desde la raíz del proyecto en PowerShell.

```powershell
.\mvnw.cmd spring-boot:run
```

En otra terminal de PowerShell, envía una solicitud con curl.

```powershell
'{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}' | curl.exe -i -H "Content-Type: application/json" --data-binary "@-" http://localhost:8080/api/prestamos/validar
```

Con cinco campos, la API responde HTTP 200. El valor de `valido` indica si el préstamo cumple las reglas. Si faltan o sobran campos, devuelve HTTP 400 con un único error de `cadena`.
