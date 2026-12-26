# --- ETAPA 1: BUILD (Construcción) ---
FROM maven:3.10.3-eclipse-temurin-25-alpine AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# --- ETAPA 2: RUNTIME (Producto final) ---
FROM azul-zulu:25-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=builder /app/target/*.jar product.jar
USER spring:spring
ENTRYPOINT ["java", "-jar", "product.jar"]
