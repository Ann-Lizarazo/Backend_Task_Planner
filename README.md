# Backend Task Planner

API REST independiente para las tareas de PLANIFICA. El backend utiliza Java, Spring Boot, PostgreSQL y Spring Data JPA.

## Requisitos

- JDK 17 o superior.
- PostgreSQL 18 (o una versión compatible).
- Conexión a Internet para la primera ejecución de Maven Wrapper y las dependencias.

## Crear la base de datos

Para crear la base `tasks_db` en una instalación local, abre pgAdmin y ejecuta una vez el contenido de `db/create-database.sql`.

Spring configura la conexión con variables de entorno. No guardes la contraseña de PostgreSQL en este repositorio.

En PowerShell, antes de iniciar el servidor, configura los datos de tu instalación:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/tasks_db"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "tu contraseña local"
.\mvnw.cmd spring-boot:run
```

Hibernate crea o actualiza la tabla `tasks` al iniciar la aplicación. El servidor escucha en `http://localhost:8080`.

## Rutas

| Método | Ruta | Resultado |
| --- | --- | --- |
| GET | `/api/tasks` | Lista las tareas |
| POST | `/api/tasks` | Crea una tarea y responde `201 Created` |
| PUT | `/api/tasks/{id}` | Actualiza una tarea |
| DELETE | `/api/tasks/{id}` | Elimina una tarea y responde `204 No Content` |

El cuerpo de POST y PUT usa esta forma:

```json
{
  "name": "Preparar el informe",
  "description": "Revisar los datos del mes",
  "dueDate": "2026-12-20",
  "status": "PENDING"
}
```

Los estados permitidos son `PENDING`, `IN_PROGRESS` y `DONE`. El nombre, la fecha y el estado son obligatorios. La descripción es opcional.

## Probar la API

Con el servidor encendido, puedes consultar las tareas desde PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/api/tasks
```

Para crear una tarea:

```powershell
$tarea = @{
  name = "Preparar el informe"
  description = "Revisar los datos del mes"
  dueDate = "2026-12-20"
  status = "PENDING"
} | ConvertTo-Json

Invoke-RestMethod `
  -Uri http://localhost:8080/api/tasks `
  -Method Post `
  -ContentType "application/json" `
  -Body $tarea
```

También puedes importar las solicitudes de GET, POST, PUT y DELETE en Postman. Los datos permanecen en PostgreSQL al reiniciar el backend.

## CORS y frontend

El backend acepta peticiones desde `http://localhost:5500` y `http://127.0.0.1:5500`, los orígenes comunes de Live Server. Para cambiar los orígenes permitidos, configura `APP_CORS_ALLOWED_ORIGINS` con una lista separada por comas.

El proyecto del backend se mantiene separado de la carpeta principal del frontend. El archivo `docs/ejemplo-fetch.js` contiene funciones para leer, crear, actualizar y eliminar tareas con Fetch API. El backend acepta los métodos GET, POST, PUT, DELETE y OPTIONS.

## Pruebas

Ejecuta las pruebas de los endpoints con:

```powershell
.\mvnw.cmd test
```

Maven Wrapper descarga Maven 3.10.3 automáticamente en la primera ejecución. No es necesario instalarlo de forma global.
