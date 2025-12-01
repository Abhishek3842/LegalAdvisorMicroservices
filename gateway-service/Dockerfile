FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=legaladvisor-build /app/gateway-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]