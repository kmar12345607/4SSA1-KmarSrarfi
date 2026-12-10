# Image du backend Spring Boot
# Le JAR est construit avant par Maven (stage "Generation du JAR" du pipeline)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]