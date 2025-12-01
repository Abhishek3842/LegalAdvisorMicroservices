FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=legaladvisor-build /app/clients-service/target/clients-service-0.0.1-SNAPSHOT.jar app.jar..
ENTRYPOINT ["java", "-jar", "app.jar"]


