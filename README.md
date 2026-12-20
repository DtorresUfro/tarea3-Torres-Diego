# Tarea 3 · Validación de préstamos de libros

**Autor** Diego Torres · [@DtorresUfro](https://github.com/DtorresUfro)

Esta API valida solicitudes de préstamo para la Biblioteca Central de la Universidad de La Frontera. Comprueba el código del libro en [libros.csv](src/main/resources/libros.csv), el RUT mediante módulo 11, el tipo de usuario y las fechas. La solicitud se valida sin guardar datos.

## Ejecución

El proyecto usa Java 21, Spring Boot 4.1.1 y Maven Wrapper. Con el JDK 21 instalado, ejecuta estos comandos desde la raíz del repositorio en PowerShell.

```powershell
git switch develop
.\mvnw.cmd spring-boot:run
```

## Validar un préstamo

El endpoint `POST /api/prestamos/validar` recibe un objeto JSON con una propiedad `cadena`. Los cinco campos deben seguir este orden.

```text
codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
```

La fecha de préstamo puede ser hoy o una fecha anterior. La devolución debe ser posterior al préstamo. El plazo máximo es de 7 días para estudiantes, 10 para funcionarios y 14 para docentes.

En otra terminal de PowerShell, envía con curl este ejemplo de un estudiante que solicita los 7 días permitidos.

```powershell
'{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}' | curl.exe -i -H "Content-Type: application/json" --data-binary "@-" http://localhost:8080/api/prestamos/validar
```

La respuesta esperada es HTTP 200. El valor de `timestamp` corresponde al instante de la validación en UTC.

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T08:32:27Z"
}
```

Si cambias la devolución al `2026-11-18`, el plazo aumenta a 8 días. La API devuelve HTTP 200 con `valido: false` y un error en `fecha_devolucion`. Si faltan o sobran campos, devuelve HTTP 400 con un único error en `cadena`.

## Pruebas y cobertura

Para ejecutar las pruebas y generar el informe de JaCoCo, usa el siguiente comando desde la raíz del proyecto.

```powershell
.\mvnw.cmd test jacoco:report "-Djacoco.append=false"
```

Abre `target/site/jacoco/index.html` en el navegador para revisar la cobertura. SonarQube importa los datos de `target/site/jacoco/jacoco.xml`.

## Informe SonarQube

Ambos análisis se ejecutaron sobre `develop`. El primero se realizó antes de crear `feature/SonarQube` y el segundo después de integrar sus cambios.

### Métricas antes y después

| Métrica | Antes | Después |
|---|---:|---:|
| Bugs | 0 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 93,3 % | 96,6 % |
| Code Smells | 0 | 0 |

Las capturas de *Overall Code* muestran las categorías *Security*, *Reliability* y *Maintainability*. Los valores de la tabla se consultaron mediante la API de SonarQube.

### Cambios en feature/SonarQube

| Commit | Problema reportado por SonarQube | Cambio realizado |
|---|---|---|
| [`4b9b854`](https://github.com/DtorresUfro/tarea3-Torres-Diego/commit/4b9b8549cb2577b6717742b2fb2a10a2e84a0e0d) | El análisis inicial registró 3 de 40 condiciones sin cubrir en el validador. | Se agregaron pruebas para una cadena nula, un RUT válido con dígito verificador K y una fecha con el mes de un solo dígito. |

Las 22 pruebas finales pasaron. JaCoCo registró las 40 ramas de decisión cubiertas y la cobertura global de SonarQube aumentó **3,3 puntos porcentuales** sin modificar la lógica de validación.
