# STAGE 1: build

# Imagen de Maven con JDK 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

# Directorio de trabajo dentro del contenedor
WORKDIR /app

# Copiamos el pom.xml
COPY pom.xml .

# Descargamos las dependencias de Maven
RUN mvn -q -e -B dependency:go-offline

# Copiamos el código fuente
COPY src ./src

# Compilamos y generamos el archivo .jar
RUN mvn -q -e -B clean package -DskipTests

# STAGE 2: run

# Imagen de Java 21 para ejecutar la aplicación
FROM eclipse-temurin:21-jre-jammy

# Creamos un usuario sin permisos de administrador
RUN useradd -ms /bin/bash spring

# Directorio de trabajo
WORKDIR /app

# Copiamos el .jar generado en la primera etapa
COPY --from=builder /app/target/*.jar app.jar

# Creamos la carpeta de imágenes y asignamos permisos
RUN mkdir -p /app/uploads && chown -R spring:spring /app

# Ejecutamos la aplicación con el usuario spring
USER spring

# Puerto interno de Spring Boot
EXPOSE 8080

# Opciones de memoria de Java
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Comando que ejecuta la aplicación
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
