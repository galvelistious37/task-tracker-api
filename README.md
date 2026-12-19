# Task Tracker API

A learning project for building a Spring Boot application with Java 27. The
application is intended to run in a Docker utility container that provides a
Java 27 image, so the host machine does not need Java 27 installed locally.

## Requirements

- Docker with Docker Compose
- A Docker image named `java27-utility` that includes Java 27 and a shell

The Compose file expects `java27-utility` to already be available locally; this
repository does not currently include instructions for building that image.
The Maven wrapper downloads Maven into a persistent container volume if needed.

## Run the application

From the project directory, start the PostgreSQL service and run the Spring Boot
application in the Java utility container:

```sh
docker compose up -d db
docker compose run --rm --service-ports spring-dev sh ./mvnw spring-boot:run
```

The application is available at <http://localhost:8080>. The current example
endpoint is `GET /tasks`, which returns `List of tasks`.

The Compose configuration connects the application to PostgreSQL and persists
the database and Maven cache in Docker volumes.

## Run tests

```sh
docker compose run --rm spring-dev sh ./mvnw test
```

## Stop the database

```sh
docker compose down
```
