FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=legaladvisor-build /app/auth-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]


