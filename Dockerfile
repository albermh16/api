FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
RUN chmod +x mvnw && ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar api-gestion.jar
EXPOSE 8080
CMD ["java", "-jar", "api-gestion.jar"]