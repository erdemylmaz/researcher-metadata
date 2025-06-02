FROM openjdk:17-jdk-slim

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

COPY src ./src

RUN ./mvnw clean install -DskipTests

EXPOSE 8085

CMD bash -c "python3 ~/external-api/app.py && java -jar target/researcher-metadata-0.0.1-SNAPSHOT.jar"