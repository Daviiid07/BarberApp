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
- Intervalos inválidos: cierre igual o anterior a la apertura, día fuera de 1 a 7, fechas pasadas o formatos de hora incorrectos.
- Tratar como solape dos intervalos contiguos (10:00-11:00 y 11:00-14:00 son válidos).
- Que un cambio de horario o un bloqueo deje fuera una cita pendiente.
- Que dos bloqueos con la misma fecha y franja provoquen un error 500 en vez de un 409.

Casos (con sesión de BARBERO y de CLIENTE):

| Caso | Entrada | Esperado |
|---|---|---|
| Normal | Listar, crear, modificar y eliminar horarios y bloqueos | 200, 201, 200 y 200; los cambios se ven en la consulta y en MySQL |
| Límite | Horario contiguo a otro del mismo día | 201, no es solape |
| Límite | Horario que se solapa con otro, o modificar uno para que se solape | 409 y sin cambios en la base |
| Límite | Bloqueo sin motivo, con motivo solo de espacios o con 255 caracteres | 201 y motivo NULL cuando está vacío |
| Límite | Bloqueo de hoy | 201 |
| Límite | Bloqueo con la misma fecha y franja que otro | 409 |
| Límite | Bloqueo contiguo a una cita pendiente | 201 |
| Límite | Cambio de horario que no afecta a ninguna cita pendiente | 200 |
| Límite | Eliminar un tramo cuando otro del mismo día cubre la cita | 200 |
| Error | Día 0 u 8, cierre ≤ apertura, horas o fechas con formato inválido, fecha pasada, motivo de 256 caracteres, campos ausentes | 400 con mensaje claro, sin 500 |
| Error | Modificar o eliminar un id inexistente | 404 |
| Error | Bloqueo que se solapa con una cita pendiente | 409 y sin cambios |
| Error | Reducir, cambiar de día o eliminar un horario dejando fuera una cita pendiente | 409 y sin cambios |
| Error | Sesión de cliente / sin sesión en cualquier operación | 403 / 401 |