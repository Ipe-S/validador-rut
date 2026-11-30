# Minuta — Sesión "Three Amigos": validación de RUT

**Fecha:** 30-11-2026 · **Duración:** 30 min (simulada) · **Modalidad:** individual, asumiendo los tres roles

> Trabajo solo, así que esta sesión la hice "cambiándome el sombrero": primero pensé como alguien de negocio,
> después como QA tratando de romperlo y al final como desarrollador viendo qué es factible.
> En la pega estas conversaciones pasan en el pasillo o por chat y casi nunca quedan escritas; aquí quise dejarlas.

## Participantes (roles)

| Rol | Pregunta que trae a la mesa |
|---|---|
| **Negocio** (dueño del producto) | ¿Qué necesita la persona que ingresa un RUT y qué le decimos si se equivoca? |
| **QA** | ¿Qué casos raros van a aparecer en la vida real y cómo sabemos que funciona? |
| **Desarrollo** | ¿Qué es razonable implementar ahora y qué dejamos para después? |

## Objetivo de la funcionalidad

Que una persona pueda saber si un RUT está bien escrito **antes** de usarlo en otro trámite, desde una página web o desde otro sistema (API).

## Discusión y acuerdos

1. **Formato de entrada.** Negocio: "la gente escribe el RUT de mil formas". QA aporta ejemplos reales: con puntos, sin puntos, sin guion, con `k` minúscula.
   → Se aceptan todos esos formatos y la respuesta siempre devuelve el RUT **normalizado** (`12345678-5`).
2. **Mensajes.** Negocio pide mensajes simples en español. Se acuerdan tres: `RUT válido`, `Dígito verificador incorrecto` y `Formato de RUT inválido`.
3. **¿Qué es "formato inválido"?** QA pregunta qué pasa con `hola-mundo` o con un RUT de 5 dígitos. Desarrollo propone separar dos casos: el texto *parece* RUT pero el dígito no calza (respuesta normal) vs. el texto *no es* un RUT (error 400).
4. **Espacios en medio del RUT** (`12 345 678-5`). QA lo levanta porque pasa al copiar desde PDF. Desarrollo: los espacios en los extremos se ignoran desde ya; los del medio quedan **fuera de esta versión** y se anotan como mejora.
5. **Página web.** Negocio quiere algo mínimo: un campo, un botón y el resultado, sin recargar. QA pide que los elementos tengan identificadores estables para automatizar.

## Criterios de aceptación

| ID | Criterio | Ejemplo acordado |
|---|---|---|
| CA-1 | Un RUT con dígito verificador correcto se informa como válido, normalizado | `12.345.678-5` → válido, `12345678-5` |
| CA-2 | Se aceptan RUT con o sin puntos/guion y con `k` minúscula | `123456785`, `10.000.013-k` → válidos |
| CA-3 | Si el dígito verificador no corresponde, se informa "Dígito verificador incorrecto" | `12.345.678-9` |
| CA-4 | Si el texto no tiene forma de RUT, la API responde error 400 con "Formato de RUT inválido" | `hola-mundo` |
| CA-5 | Desde la página, la persona ingresa un RUT, presiona **Validar** y ve el resultado sin recargar | `12.345.678-5` → "RUT válido" |

## Ejemplos discutidos (tabla para el Scenario Outline)

| RUT ingresado | ¿Válido? | Mensaje esperado |
|---|---|---|
| 12.345.678-5 | sí | RUT válido |
| 123456785 | sí | RUT válido |
| 10.000.013-k | sí | RUT válido |
| 1.000.005-K | sí | RUT válido |
| 12.345.678-9 | no | Dígito verificador incorrecto |
| 12.345.678-K | no | Dígito verificador incorrecto |

## Trazabilidad criterio → escenario

Todos los criterios están automatizados en `src/test/resources/features/validacion_rut.feature`:

| Criterio | Escenario |
|---|---|
| CA-1 | `Validar un RUT correcto` |
| CA-2, CA-3 | `Esquema del escenario: Validar distintos formatos y dígitos` |
| CA-4 | `Rechazar un texto que no es RUT` |
| CA-5 | `Validar un RUT desde la página web` (`@ui`, Selenium) |

## Pendientes

- ~~Aceptar espacios en medio del RUT~~ → **resuelto en el hotfix 1.0.1** (se agregó el ejemplo `12 345 678-5` al esquema).
