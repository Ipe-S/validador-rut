# =============================================================================
# Imagen del validador de RUT (artefacto que recorre el deployment pipeline)
#
# Multi-stage: se compila con el JDK y se ejecuta con un JRE liviano.
# Así la imagen final no lleva Maven, código fuente ni herramientas de build.
# =============================================================================

# ---------- Etapa 1: build ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /fuente

# Primero solo lo que define dependencias: si el código cambia pero el pom no,
# Docker reutiliza esta capa y no vuelve a descargar todo.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B --no-transfer-progress dependency:go-offline

COPY src/ src/
# Las pruebas ya corrieron en el CI: aquí solo se empaqueta
RUN ./mvnw -B --no-transfer-progress package -DskipTests

# ---------- Etapa 2: runtime ----------
FROM eclipse-temurin:17-jre

# Versión del artefacto (ej. 1.0.0-a1b2c3d). La informa /api/health.
ARG VERSION=dev
ENV APP_VERSION=${VERSION}
LABEL org.opencontainers.image.title="validador-rut" \
      org.opencontainers.image.version="${VERSION}" \
      org.opencontainers.image.source="https://github.com/Ipe-S/validador-rut"

# Usuario sin privilegios: si alguien explotara la app, no sería root en el contenedor
RUN groupadd --system app && useradd --system --gid app --no-create-home app
WORKDIR /app
COPY --from=build /fuente/target/validador-rut-*.jar app.jar
USER app

EXPOSE 8080
# curl viene en la imagen base de Temurin (Ubuntu); sirve para que Docker sepa si está sana
HEALTHCHECK --interval=5s --timeout=3s --start-period=20s --retries=3 \
    CMD curl -fs http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
