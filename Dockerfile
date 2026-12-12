# Imagem para hospedar a loja (Railway, Render, Fly.io ou qualquer servidor com Docker).
# 1) compila o projeto com Maven e Java 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# 2) roda so o .jar, numa imagem menor
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/fs-brownies.jar app.jar

# fuso da loja, modo producao (exige ADMIN_SENHA) e pasta das fotos enviadas pelo painel
ENV TZ=America/Fortaleza \
    LOJA_FUSO=America/Fortaleza \
    LOJA_PRODUCAO=true \
    UPLOADS_DIR=/app/uploads \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"
RUN mkdir -p /app/uploads

EXPOSE 8080
CMD ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
