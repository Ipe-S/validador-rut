# language: es
# Criterios acordados en la sesión Three Amigos (docs/three-amigos.md).
# Se ejecutan contra un ambiente levantado (URL en -Dbase.url), no contra un mock.
@acceptance
Característica: Validación de RUT chileno
  Como persona que debe ingresar un RUT en un trámite
  Quiero saber si está bien escrito antes de usarlo
  Para no equivocarme y tener que repetir el trámite

  Escenario: Validar un RUT correcto
    Dado que el servicio de validación está disponible
    Cuando valido el RUT "12.345.678-5"
    Entonces el RUT se informa como válido
    Y el RUT normalizado es "12345678-5"

  Esquema del escenario: Validar distintos formatos y dígitos
    Dado que el servicio de validación está disponible
    Cuando valido el RUT "<rut>"
    Entonces el resultado de validez es "<valido>"
    Y el mensaje es "<mensaje>"

    Ejemplos:
      | rut          | valido | mensaje                       |
      | 12.345.678-5 | sí     | RUT válido                    |
      | 123456785    | sí     | RUT válido                    |
      | 10.000.013-k | sí     | RUT válido                    |
      | 1.000.005-K  | sí     | RUT válido                    |
      | 12 345 678-5 | sí     | RUT válido                    |
      | 12.345.678-9 | no     | Dígito verificador incorrecto |
      | 12.345.678-K | no     | Dígito verificador incorrecto |

  Escenario: Rechazar un texto que no es RUT
    Dado que el servicio de validación está disponible
    Cuando valido el RUT "hola-mundo"
    Entonces la respuesta es un error de formato con el mensaje "Formato de RUT inválido"

  @ui
  Escenario: Validar un RUT desde la página web
    Dado que abro la página del validador
    Cuando ingreso el RUT "12.345.678-5" y presiono Validar
    Entonces la página muestra "RUT válido"
