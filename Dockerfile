FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

COPY mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw

COPY producto/backend/pom.xml producto/backend/pom.xml
COPY producto/backend/src producto/backend/src
RUN ./mvnw -f producto/backend/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/producto/backend/target/*.jar app.jar
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
