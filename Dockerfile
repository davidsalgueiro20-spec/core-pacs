# ==========================================
# Build da Aplicação
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copia os ficheiros do Maven para aproveitar a cache de dependências
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e realiza o build da aplicação
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Imagem Final de Execução
# ==========================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Cria um utilizador sem privilégios de root para maior segurança
# Cria os diretórios de config e de logs dando permissão ao pacsuser
RUN addgroup -S pacsgroup && adduser -S pacsuser -G pacsgroup \
    && mkdir -p /app/config /app/logs \
    && chown -R pacsuser:pacsgroup /app
USER pacsuser:pacsgroup

# Copia apenas o JAR gerado na etapa de build
COPY --from=build /app/target/*.jar app.jar

# Expõe a porta configurada no teu application.properties/yml
EXPOSE 8026

# Variáveis de ambiente padrão (podem ser sobrescritas no docker-compose)
#ENV SPRING_PROFILES_ACTIVE=prod

# Comando para iniciar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]

# O Spring Boot vai procurar automaticamente o application.properties na pasta /app/config/
#ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.import=optional:file:/app/config/application.properties"]