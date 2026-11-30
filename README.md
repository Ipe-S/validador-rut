# validador-rut

[![CI](https://github.com/Ipe-S/validador-rut/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Ipe-S/validador-rut/actions/workflows/ci.yml)
[![Deploy](https://github.com/Ipe-S/validador-rut/actions/workflows/deploy.yml/badge.svg?event=push)](https://github.com/Ipe-S/validador-rut/actions/workflows/deploy.yml)
![Java 17](https://img.shields.io/badge/Java-17-blue)
![Versión](https://img.shields.io/github/v/tag/Ipe-S/validador-rut?label=versi%C3%B3n)

Proyecto del **Examen Final de Automatización de Pruebas** (IPLACEX, Ingeniería en Sistemas).

Es un validador de RUT chileno, con API REST y una página web, y lo usé como excusa para armar
lo que pide el examen: un repositorio con GitFlow y Maven, un pipeline de integración continua con
dos tipos de pruebas, y un deployment pipeline con pruebas de aceptación, despliegue Blue-Green y rollback.

Elegí el RUT porque es un problema real y conocido —en la pega me ha tocado ver más de un validador
que no acepta la `k` minúscula o que se cae con los puntos— y porque tiene lógica suficiente
(módulo 11, formatos, casos borde) para que las pruebas signifiquen algo.

---

## Contenido

1. [Qué hace la aplicación](#1-qué-hace-la-aplicación)
2. [Estrategia de pruebas](#2-estrategia-de-pruebas)
3. [Requisitos](#3-requisitos)
4. [Cómo ejecutar las pruebas](#4-cómo-ejecutar-las-pruebas)
5. [Pipelines](#5-pipelines)
6. [Ambiente Blue-Green en tu PC](#6-ambiente-blue-green-en-tu-pc)
7. [Flujo de ramas (GitFlow)](#7-flujo-de-ramas-gitflow)
8. [Estructura del proyecto](#8-estructura-del-proyecto)
9. [Evidencias](#9-evidencias)
10. [Lo que aprendí en el camino](#10-lo-que-aprendí-en-el-camino)

---

## 1. Qué hace la aplicación

| Endpoint | Respuesta |
|---|---|
| `GET /api/rut/12.345.678-5` | `200 {"rut":"12345678-5","valido":true,"mensaje":"RUT válido"}` |
| `GET /api/rut/12.345.678-9` | `200 {"rut":"12345678-9","valido":false,"mensaje":"Dígito verificador incorrecto"}` |
| `GET /api/rut/hola-mundo` | `400 {"mensaje":"Formato de RUT inválido"}` |
| `GET /api/health` | `200 {"status":"UP","version":"1.0.1-637e6f7","color":"blue"}` |
| `GET /` | Página con un campo, un botón **Validar** y el resultado |

Acepta el RUT con o sin puntos y guion, con `k` minúscula y con espacios (desde la `1.0.1`).

`/api/health` informa **versión** y **color** (blue/green) para saber qué está atendiendo el tráfico.
La variable `SIMULAR_FALLA` (`ninguna` | `aceptacion` | `degradacion`) permite simular una versión
defectuosa para demostrar el gate y el rollback **sin subir código roto** al repositorio.

## 2. Estrategia de pruebas

Seguí la pirámide de pruebas del material de la Unidad II: muchas pruebas rápidas abajo y pocas
pruebas caras arriba. Cada nivel corre en un momento distinto del pipeline.

```mermaid
flowchart BT
    U["<b>Unitarias</b> · 37 · JUnit 5<br/>lógica pura, sin servidor · &lt; 1 s"]
    I["<b>Integración</b> · 5 · Spring Boot Test + REST Assured<br/>la app completa, por HTTP"]
    A["<b>Aceptación</b> · 10 escenarios · Cucumber + Selenium<br/>contra el ambiente desplegado"]
    U --> I --> A
```

| Nivel | Qué prueba | Cómo se llama | Cuándo corre |
|---|---|---|---|
| Unitarias | Módulo 11, formatos, casos borde, falla simulada | `*Test.java` (Surefire) | CI, en cada push y PR |
| Integración | Controladores + validador + manejo de errores por HTTP | `*IT.java` (Failsafe) | CI, si pasaron las unitarias |
| Aceptación | Criterios de negocio (Gherkin en español) y la página con Selenium | `AceptacionSuite` + `.feature` | Deployment pipeline, contra green |

Algunas decisiones:

- **Atomicidad:** cada prueba crea su propio objeto y verifica una sola cosa; ninguna depende del orden.
  Para probar "la app se degrada a los 90 s" no espero 90 s: el simulador recibe un `Clock` y en la prueba lo adelanto.
- **Los criterios de aceptación salen de una sesión Three Amigos** ([`docs/three-amigos.md`](docs/three-amigos.md)), y cada criterio tiene su escenario.
- **Los step definitions son delgados:** la lógica HTTP vive en `ClienteApiRut` y la de la página en el Page Object `PaginaValidador`.
- **Cobertura mínima de 80 %** en el paquete `validacion` (JaCoCo): si baja, la build falla.
- **Un gate que nunca falla no protege nada:** lo probé corriendo los escenarios contra una versión con `SIMULAR_FALLA=aceptacion` y fallaron justo los que debían.

## 3. Requisitos

- **Java 17** (no hace falta instalar Maven: el proyecto trae Maven Wrapper `mvnw`).
- **Git**.
- **Docker** con Docker Compose (solo para el ambiente Blue-Green).
- **Google Chrome** (solo para el escenario de interfaz con Selenium).

En Windows, los comandos de este README son para **Git Bash**.

## 4. Cómo ejecutar las pruebas

```bash
git clone https://github.com/Ipe-S/validador-rut.git
cd validador-rut

./mvnw test                 # solo unitarias (rápidas)
./mvnw verify               # unitarias + integración + regla de cobertura
```

Reportes que quedan en `target/`:

| Reporte | Ruta |
|---|---|
| Unitarias (Surefire) | `target/surefire-reports/` |
| Integración (Failsafe) | `target/failsafe-reports/` |
| Cobertura (JaCoCo) | `target/site/jacoco/index.html` |

**Pruebas de aceptación** (necesitan la app corriendo):

```bash
./mvnw package -DskipTests
cp target/validador-rut-*.jar /tmp/app.jar    # ver nota
java -jar /tmp/app.jar &                      # queda en http://localhost:8080 (o agrega --server.port=XXXX)

./mvnw -Pacceptance verify -Dbase.url=http://localhost:8080
# reporte: target/cucumber-report.html
```

> **Nota:** en Windows, si corres la app directo desde `target/`, el `.jar` queda bloqueado y el siguiente
> `./mvnw package` falla con *"Unable to rename ...jar"*. Por eso la copio antes de ejecutarla.

## 5. Pipelines

```mermaid
flowchart LR
    subgraph CI["CI · .github/workflows/ci.yml · cada push y PR"]
        B[Build] --> UT[Unit Tests] --> IT[Integration Tests]
    end
    subgraph CD["Deploy · .github/workflows/deploy.yml · tags v* o manual"]
        BP[Build & Push<br/>imagen a GHCR] --> D1[blue = versión estable]
        D1 --> D2[green = versión nueva] --> S[Smoke] --> G{Acceptance<br/>gate}
        G -- falla --> X[green se detiene<br/>tráfico sigue en blue]
        G -- pasa --> SW[Switch a green] --> M{Monitoreo<br/>150 s}
        M -- 503 --> RB[ROLLBACK a blue]
        M -- OK --> OK[Despliegue exitoso]
    end
    IT -. release / hotfix + tag .-> BP
```

### CI ([`ci.yml`](.github/workflows/ci.yml)) — Actividad 2

- **Build → Unit Tests → Integration Tests**, encadenados con `needs`: si un job falla, los siguientes no corren (*fail fast*).
- Corre en cada push a `main`, `develop`, `feature/**`, `release/**`, `hotfix/**` y en cada PR a `develop`/`main`.
- Publica los reportes como artefactos descargables y una tabla de resultados en el resumen de la ejecución.
- `main` y `develop` están protegidas: no se puede hacer push directo y un PR solo se fusiona si los **tres** checks pasan.
- El [`Jenkinsfile`](Jenkinsfile) es una **referencia** equivalente (no se ejecuta) para mostrar la relación con lo visto en clases.

### Deployment pipeline ([`deploy.yml`](.github/workflows/deploy.yml)) — Actividad 3

- Se dispara al publicar un tag `v*` o a mano (*Actions → Deploy → Run workflow*) con el parámetro `simular_falla`.
- La imagen se etiqueta `ghcr.io/ipe-s/validador-rut:<versión>-<sha>` y es **la misma** en todos los pasos.
- El ambiente de prueba (blue, green y el proxy Nginx) vive dentro del runner mientras dura el job.
- Al final sube `deploy-log.json` con quién lo disparó, el commit, las imágenes y el resultado de cada etapa (auditoría).

Para lanzarlo desde la terminal con [GitHub CLI](https://cli.github.com/):

```bash
gh workflow run deploy.yml --ref main -f simular_falla=ninguna       # despliegue normal
gh workflow run deploy.yml --ref main -f simular_falla=aceptacion    # el gate rechaza la versión
gh workflow run deploy.yml --ref main -f simular_falla=degradacion   # switch y luego ROLLBACK
```

## 6. Ambiente Blue-Green en tu PC

Los mismos scripts que usa el pipeline sirven en local. Las imágenes son públicas en GHCR.

```bash
scripts/deploy.sh blue  ghcr.io/ipe-s/validador-rut:1.0.0-dabf13e   # versión estable
scripts/deploy.sh green ghcr.io/ipe-s/validador-rut:1.0.1-637e6f7   # versión nueva, sin tráfico
scripts/smoke.sh  green                                              # ¿green responde sana?
scripts/switch.sh green                                              # el proxy pasa el tráfico a green
scripts/rollback.sh                                                  # vuelve a blue con un comando

curl http://localhost:8080/api/health      # mira cómo cambian "version" y "color"
docker compose -p validador-rut down       # apagar todo
```

Puertos: proxy `8080`, blue `8081`, green `8082`. La primera vez, `deploy/.env` se crea solo desde
[`deploy/.env.example`](deploy/.env.example). Si alguno de esos puertos está ocupado, créalo tú **antes** de empezar
y cambia el puerto (en mi PC el 8080 lo usa otro proyecto, así que dejé el proxy en el 8090):

```bash
cp deploy/.env.example deploy/.env
sed -i 's/^PUERTO_PROXY=.*/PUERTO_PROXY=8090/' deploy/.env    # y usa :8090 en los curl
```

Para ver un rollback "de verdad" en local:

```bash
sed -i 's/^SIMULAR_FALLA_TRAS_SEGUNDOS=.*/SIMULAR_FALLA_TRAS_SEGUNDOS=15/' deploy/.env
scripts/deploy.sh green ghcr.io/ipe-s/validador-rut:1.0.1-637e6f7 degradacion
scripts/switch.sh green
scripts/monitor.sh 40 5 || scripts/rollback.sh    # a los ~15 s green responde 503 → rollback
```

## 7. Flujo de ramas (GitFlow)

| Rama | Para qué |
|---|---|
| `main` | Solo versiones liberadas, cada una con tag (`v1.0.0`, `v1.0.1`) |
| `develop` | Integración de lo terminado |
| `feature/*` | Una funcionalidad; entra a `develop` por PR con el CI en verde |
| `release/*` | Preparar una versión; va a `main` (tag) y vuelve a `develop` |
| `hotfix/*` | Arreglo urgente desde `main`; va a `main` (tag) y a `develop` |

Los commits siguen *Conventional Commits* en español (`feat:`, `fix:`, `test:`, `ci:`, `docs:`, `chore:`).
Elegí GitFlow y no Trunk-Based porque, para un proyecto con versiones que se liberan y se corrigen
(como el hotfix `1.0.1`), deja más claro qué está en producción y de dónde salió cada cambio.

## 8. Estructura del proyecto

```text
validador-rut/
├── .github/workflows/
│   ├── ci.yml                 # CI: build → unitarias → integración
│   └── deploy.yml             # deployment pipeline Blue-Green
├── deploy/
│   ├── docker-compose.yml     # app-blue, app-green y proxy Nginx
│   ├── nginx/default.conf     # proxy; la ranura activa sale de nginx/activo/active.conf
│   └── .env.example           # puertos, imágenes y falla simulada
├── scripts/                   # deploy, smoke, switch, monitor y rollback
├── src/main/java/cl/iplacex/validadorrut/
│   ├── validacion/            # dominio: ValidadorRut (módulo 11), sin Spring
│   ├── api/                   # controladores REST y manejo de errores
│   └── simulacion/            # SimuladorFalla (solo para las demos)
├── src/main/resources/static/ # index.html
├── src/test/java/cl/iplacex/validadorrut/
│   ├── validacion/, simulacion/   # unitarias (*Test)
│   ├── integracion/               # integración (*IT)
│   └── aceptacion/                # suite Cucumber, pasos y soporte (Page Object, cliente API)
├── src/test/resources/features/   # validacion_rut.feature (Gherkin en español)
├── docs/                      # minuta Three Amigos y evidencias
├── Dockerfile                 # multi-stage, JRE 17, usuario no root
├── Jenkinsfile                # referencia equivalente al CI (no se ejecuta)
└── pom.xml                    # dependencias con versión fija, Surefire, Failsafe, JaCoCo, perfil acceptance
```

| Archivo clave | Para qué sirve |
|---|---|
| `pom.xml` | Le dice a Maven qué librerías usar (con versión fija, para que todos usemos las mismas), cómo compilar y qué pruebas correr en cada fase |
| `mvnw` | Maven Wrapper: descarga la versión exacta de Maven la primera vez, así nadie tiene que instalarlo |
| `.gitignore` | Deja fuera de Git lo que se genera (`target/`), la config del IDE y los secretos (`.env`) |
| `.gitattributes` | Obliga a que los scripts `.sh` y `mvnw` queden con fin de línea LF aunque se editen en Windows |

## 9. Evidencias

Todas las capturas están en [`docs/evidencias/`](docs/evidencias/).

| Actividad | Evidencia |
|---|---|
| 1 · Git + Maven | [Historial GitFlow](docs/evidencias/actividad-1/01-git-log.png) · [ramas](docs/evidencias/actividad-1/02-ramas-github.png) · [PR fusionado](docs/evidencias/actividad-1/03-pr-1-fusionado.png) · [pom.xml](docs/evidencias/actividad-1/04-pom-xml.png) |
| 2 · CI | [3 jobs en verde](docs/evidencias/actividad-2/01-ci-verde-3-jobs.png) · [38 pruebas](docs/evidencias/actividad-2/02-resumen-pruebas.png) · [fail fast](docs/evidencias/actividad-2/04-fail-fast-unitarias-rojo.png) · [push a main rechazado](docs/evidencias/actividad-2/06-push-directo-rechazado.png) · [cobertura](docs/evidencias/actividad-2/07-cobertura-jacoco.png) |
| 3 · Deploy | [ciclo local](docs/evidencias/actividad-3/04-local-ciclo-terminal.png) · [gate rechazado](docs/evidencias/actividad-3/06b-gate-rechazado-detalle.png) · [rollback automático](docs/evidencias/actividad-3/07b-rollback-detalle.png) · [reporte Cucumber](docs/evidencias/actividad-3/08-reporte-cucumber.png) · [imágenes GHCR](docs/evidencias/actividad-3/09-imagenes-ghcr.png) |

Ejecuciones que se pueden revisar directo en GitHub:

- CI en verde en `develop`: [ejecución #9](https://github.com/Ipe-S/validador-rut/actions/runs/46506852040)
- Fail fast (aserción rota a propósito): [ejecución #6](https://github.com/Ipe-S/validador-rut/actions/runs/46506185824)
- Deploy `v1.0.1` (blue 1.0.0 → green 1.0.1): [ejecución](https://github.com/Ipe-S/validador-rut/actions/runs/46513219911)
- Gate rechazado: [ejecución](https://github.com/Ipe-S/validador-rut/actions/runs/46515811616)
- Rollback automático: [ejecución](https://github.com/Ipe-S/validador-rut/actions/runs/46514451240)

![Rollback automático](docs/evidencias/actividad-3/07b-rollback-detalle.png)

## 10. Lo que aprendí en el camino

No todo salió a la primera, y creo que eso es lo más útil de contar:

- **La demo de *fail fast* destapó un bug mío.** Rompí una aserción esperando ver "Unit Tests" en rojo… y falló *Build*. Una configuración de Surefire hacía que `-DskipTests` se ignorara. Sin la demo no me habría dado cuenta.
- **Mi protección de ramas tenía un hoyo.** Exigía solo el check de integración; cuando falló una unitaria (por un HTTP 429 de Maven Central), el de integración quedó *omitido*, GitHub lo contó como aprobado y el PR se pudo fusionar. Ahora se exigen los tres.
- **Una variable de entorno global se coló donde no debía.** `SIMULAR_FALLA` estaba definida para todo el workflow de deploy y "rompió" las pruebas del build. Ahora el pipeline usa otro nombre y las pruebas de integración fijan el valor.
- **Medir antes de suponer:** ajusté las ventanas de tiempo del monitoreo con los tiempos reales del pipeline, no a ojo.

---

[Ipe-S](https://github.com/Ipe-S) · Examen Final Automatización de Pruebas · IPLACEX · 2026
