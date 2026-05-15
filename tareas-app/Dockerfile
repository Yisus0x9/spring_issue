FROM openjdk:17

COPY . /app
WORKDIR /app

RUN apt-get update && apt-get install -y maven
RUN mvn clean package -DskipTests

EXPOSE 8080

CMD ["java", "-jar", "target/tareas-app-1.0.0-SNAPSHOT.jar"]
