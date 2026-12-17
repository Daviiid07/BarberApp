# Procedimiento de comprobación

Define cómo decido que una tarea de BarberApp está bien hecha. Se escribe una vez y se aplica a cada tarea. Primera aplicación: T05 (registro e inicio de sesión).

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
3. Ejecutar los casos de la tarea y anotar el resultado obtenido.
4. Registrar el resultado en la Issue, enlazando el commit comprobado.

## Aplicación a T05: registro e inicio de sesión

Qué podría fallar:

- Registrar un email que ya existe (el email es único).
- Que el registro público permita asignarse el rol BARBERO.
- Guardar o devolver la contraseña sin protegerla (debe guardarse el hash).
- Aceptar un login con credenciales incorrectas.

Casos:

| Caso | Entrada | Esperado |
|---|---|---|
| Normal | Registro de un cliente nuevo y login con esas credenciales | Se crea el usuario con rol CLIENTE, la contraseña se guarda como hash, el login es correcto y la respuesta no incluye la contraseña |
| Límite | Registro con un email ya existente | Se rechaza y no se crea un segundo usuario |
| Límite | Registro enviando el rol BARBERO | No se asigna el rol BARBERO: el usuario queda como CLIENTE o se rechaza |
| Error | Login con contraseña incorrecta | Se rechaza y no se inicia sesión |

## Plantilla del comentario en la Issue

Comprobación según «Procedimiento de comprobación» (docs/procedimiento-comprobacion.md)
Versión: https://github.com/Daviiid07/BarberApp/commit/HASH

| Caso | Entrada | Esperado | Obtenido | Ok |
|---|---|---|---|---|
| Normal | | | | |
| Límite | | | | |
| Error | | | | |

Incidencias: ninguna / describir cuál
Estado: En curso / Terminado, porque ...
