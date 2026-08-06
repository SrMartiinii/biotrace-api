# ---------- Etapa 1: compilación ----------
# Usamos una imagen con Maven y JDK solo para construir el JAR.
# Esta etapa NO acaba en la imagen final: es un "andamio" que se descarta.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copiamos primero el pom solo. Docker cachea por capas: mientras el pom
# no cambie, no vuelve a descargar dependencias en cada build.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Ahora sí el código fuente
COPY src ./src
RUN mvn clean package -DskipTests

# ---------- Etapa 2: ejecución ----------
# Imagen final mucho más ligera: solo el runtime de Java, sin Maven
# ni código fuente. Menos peso y menos superficie de ataque.
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Ejecutar como usuario sin privilegios, no como root.
# Si alguien compromete la app, no controla el contenedor.
RUN addgroup -S biotrace && adduser -S biotrace -G biotrace
USER biotrace

# Copiamos solo el JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]