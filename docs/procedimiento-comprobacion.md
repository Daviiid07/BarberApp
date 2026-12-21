# Procedimiento de comprobación

Define cómo decido que una tarea de BarberApp está bien hecha. Se escribe una vez y se aplica a cada tarea. Aplicado a: T05 (registro e inicio de sesión). Preparado para: T06 (horarios y bloqueos).

## Tareas que cubre

Tareas de backend que acceden a la base de datos o aplican reglas de negocio y seguridad: T03 a T09.

## Procedimiento

| Decisión | Qué hago | Por qué |
|---|---|---|
| Qué compruebo | Los criterios de aceptación de la tarea y las reglas de negocio y seguridad que afecta, con los datos de `database/data.sql` | Las reglas se aplican en Java (no hay triggers ni procedimientos almacenados), así que un fallo dejaría datos incoherentes o expondría datos de usuarios |
| Cuándo | Antes de cerrar la tarea, con el código ya subido a GitHub y el commit enlazado | Así la versión que enlazo en la Issue es exactamente la que he comprobado |
| Cómo | Mínimo un caso normal, uno límite y uno de error, llamando al endpoint | Las restricciones del proyecto (email único, roles, contraseñas) solo se ven en los casos límite y de error |
| Evidencia | Un comentario en la Issue con la versión, la tabla de casos y las incidencias | Permite demostrar qué se comprobó, con qué datos y con qué resultado |
| Si falla | La Issue sigue abierta y En curso, con el fallo registrado y el siguiente paso | Evita dar por terminada una tarea que no se ha comprobado |

## Cómo repetirla

1. Cargar los datos de prueba (`database/data.sql`).
2. Arrancar la aplicación con las variables de entorno `DB_USER` y `DB_PASSWORD`.
3. Ejecutar los casos de la tarea con una herramienta que envíe peticiones HTTP (Postman, Insomnia o similar) y anotar el resultado obtenido.
4. Registrar el resultado en la Issue, enlazando el commit comprobado.
5. Borrar los datos de prueba creados, comprobando antes con un `SELECT` que solo se eliminan filas de prueba.

## Datos de prueba para los casos

- Los usuarios de `data.sql` no sirven para probar el login: su hash no corresponde a una contraseña conocida.
- Para las pruebas se registran usuarios nuevos con emails `...@test.com`.
- Para probar el rol BARBERO se registra un usuario y se cambia su rol a `BARBERO` directamente en MySQL, solo en el entorno de pruebas.

## T05: registro e inicio de sesión

Qué podría fallar:

- Registrar un email que ya existe (el email es único).
- Que el registro público permita asignarse el rol BARBERO.
- Guardar o devolver la contraseña sin protegerla (debe guardarse el hash).
- Aceptar un login con credenciales incorrectas.
- Revelar qué emails están registrados por el mensaje de error del login.
- Usar sesiones sin cambiar su identificador tras el login.
- Que un usuario sin sesión acceda como si estuviera autenticado.

Casos:

| Caso | Entrada | Esperado |
|---|---|---|
| Normal | Registro de un cliente nuevo y login con esas credenciales | 201 en el registro. En la base: `rol` CLIENTE, `contrasena` con hash de 60 caracteres que empieza por `$2`, email en minúsculas. Login 200 con cookie `JSESSIONID`, sin hash ni contraseña en la respuesta |
| Límite | Registro con un email ya existente (también con otras mayúsculas) | 409 y no se crea un segundo usuario |
| Límite | Registro enviando `"rol": "BARBERO"` | No se asigna BARBERO: el usuario queda como CLIENTE |
| Límite | Login con email en mayúsculas y con espacios | 200 |
| Límite | Contraseña de 8 caracteres (mínimo) y de más de 72 bytes | 201 con 8; 400 con más de 72 bytes |
| Error | Registro con datos inválidos (contraseña corta, email sin formato, campo ausente) | 400 con un mensaje claro, nunca un 500 |
| Error | Login con contraseña incorrecta y login con email inexistente | 401 con exactamente el mismo mensaje en los dos |
| Error | Login con email `' OR '1'='1` | 401, sin error SQL |
| Normal | Usuario autenticado consulta quién es (`GET /api/auth/me`) | 200 con sus datos y su rol, sin contraseña ni hash |
| Error | `GET /api/auth/me` sin sesión | 401 |
| Normal | Cerrar sesión (`POST /api/auth/logout`) | 200 y la sesión queda invalidada |
| Error | `GET /api/auth/me` con la cookie anterior después del logout | 401 |
| Normal | Login de un usuario con rol BARBERO y otro CLIENTE | `me` devuelve el rol correcto en cada caso |

Correspondencia con los criterios de la Issue de T05:

| Criterio | Casos que lo demuestran |
|---|---|
| Registro de nuevos clientes | Normal (registro) |
| Validación de los datos de registro | Error (datos inválidos) y límites de contraseña |
| Comprobación de correos duplicados | Límite (email existente) |
| Contraseñas con BCrypt | Normal (hash de 60 caracteres en la base) |
| Inicio de sesión | Normal (login) |
| Validación de las credenciales | Error (contraseña incorrecta, email inexistente) |
| Identificación del usuario autenticado | `me` con y sin sesión |
| Diferenciación entre roles | `me` con BARBERO y con CLIENTE |
| Cierre de sesión | Logout y `me` posterior |
| Pruebas realizadas | Comentario con la tabla de casos en la Issue |

## T06: gestión de horarios y bloqueos

Qué podría fallar:

- Que un cliente (o alguien sin sesión) cree, modifique o elimine horarios o bloqueos.
- Horarios que se solapan entre sí en el mismo día de la semana.
- Intervalos inválidos: hora de cierre igual o anterior a la de apertura, o día de la semana fuera de 1 a 7.
- Tratar como solape dos intervalos contiguos (10:00-12:00 y 12:00-14:00 son válidos).
- Que un cambio de horario o un bloqueo invalide citas pendientes ya existentes.
- Que un cambio se pierda al reiniciar la aplicación (la persistencia debe estar en la base de datos).

Casos (se concretan al implementar; se necesita una sesión de BARBERO y otra de CLIENTE):

| Caso | Entrada | Esperado |
|---|---|---|
| Normal | El barbero crea un horario (por ejemplo, lunes de 10:00 a 14:00) y lo consulta | 201; el horario aparece en la consulta y en la base de datos |
| Normal | El barbero modifica y elimina un horario | Los cambios se reflejan en la consulta y en la base de datos |
| Normal | El barbero crea un bloqueo con fecha, hora de inicio y fin | 201; aparece en la consulta |
| Límite | Crear un horario contiguo a otro (12:00-14:00 tras 10:00-12:00) | Se acepta, no es solape |
| Límite | Crear un horario que se solapa con otro del mismo día | Se rechaza (409 o 400) y no se crea |
| Límite | Modificar un horario para que se solape con otro | Se rechaza y el original queda intacto |
| Límite | Crear un bloqueo sobre una hora con una cita pendiente existente | No se anula la cita; el comportamiento queda definido y registrado |
| Error | Hora de cierre menor o igual que la de apertura | 400 |
| Error | Día de la semana 0 u 8, u hora con formato inválido | 400, nunca un 500 |
| Error | Un cliente intenta crear, modificar o eliminar | 403 y no se modifica nada |
| Error | Un usuario sin sesión intenta cualquier operación | 401 |
| Error | Modificar o eliminar un id que no existe | 404 |

Correspondencia con los criterios de T06 (a confirmar con la Issue): consulta, creación, modificación y eliminación, validación de intervalos y solapamientos, protección de citas pendientes, autorización del barbero y persistencia.

## Plantilla del comentario en la Issue

```markdown
Comprobación según «Procedimiento de comprobación» (docs/procedimiento-comprobacion.md)
Versión: https://github.com/Daviiid07/BarberApp/commit/HASH

| Caso | Entrada | Esperado | Obtenido | Ok |
|---|---|---|---|---|
| Normal | | | | |
| Límite | | | | |
| Error | | | | |

Incidencias: ninguna / describir cuál
Estado: En curso / Terminado, porque ...
```
| Error | | | | |

Incidencias: ninguna / describir cuál
Estado: En curso / Terminado, porque ...
