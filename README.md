# Task Tracker API

A hands-on Java 27 and Spring Boot learning project for building a database-backed REST API. The application runs in a Docker development container and uses PostgreSQL 17 in a separate container. Java 27 does not need to be installed on the host.

The project emphasizes understanding Spring MVC, dependency injection, Spring Data JPA, Hibernate, Docker networking, persistence, and engineering tradeoffs. It is being developed incrementally as a potential portfolio project.

## Requirements

- Docker and Docker Compose
- A locally available `java27-utility` image with Java 27 and a shell
- Git (recommended)
- Postman or another HTTP client (for testing the API)

The existing utility image can be built from the [Java 27 utility container repository](https://github.com/galvelistious37/java-27-utility-container):

```sh
git clone https://github.com/galvelistious37/java-27-utility-container.git
docker build -t java27-utility java-27-utility-container
```

The Maven wrapper runs inside the development container; Maven downloads are cached in a named Docker volume.

## Architecture

The Docker Compose setup has two services:

- **`spring-dev`**: Uses `java27-utility`, bind-mounts project sources at `/workspace`, exposes application port `8080`, and connects to PostgreSQL over the Compose network. The configuration waits for the database health check.
- **`db`**: Uses `postgres:17`, hosts the `tasks` database, and stores database files in the `postgres-data` named volume. Port `5432` is not published to the Windows host.

Application request flow:

`HTTP client -> TaskController -> TaskService -> TaskRepository -> Spring Data JPA / Hibernate -> PostgreSQL`

Spring Data JPA creates the repository implementation at runtime. Hibernate maps the `Task` entity to the database table. The development configuration uses `spring.jpa.hibernate.ddl-auto=update` to create or update the schema automatically. This is convenient for learning, but controlled migrations are preferable for production.

## Local configuration

Keep local database credentials in a `.env` file alongside the Compose configuration, rather than committing them to Git.

Example `.env` contents for **local development only**:

```dotenv
POSTGRES_DB=tasks
POSTGRES_USER=postgres
POSTGRES_PASSWORD=replace_with_local_password
```

The Compose configuration should use these variables for the database service and pass the appropriate Spring datasource settings to the application service. The application connects to `jdbc:postgresql://db:5432/tasks`, where `db` is the Compose service hostname.

Add `.env` to `.gitignore` and commit a safe `.env.example` template instead. Do not commit real passwords. If a password was previously committed, removing it from the latest file does not remove it from Git history; rotate it before publishing. A `.env` file is a local development convenience, not a production secrets-management solution.

> Note: Verify that the Compose variable names match your local configuration before starting the services. Changing credentials in `.env` does not automatically change credentials stored in an already initialized PostgreSQL data volume.

## Run the application

From the project directory, start PostgreSQL:

```sh
docker compose up -d db
```

Then open a shell in the Java development container:

```sh
docker compose run --rm --service-ports spring-dev bash
```

Inside the container, start Spring Boot:

```sh
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080` when the service starts successfully.

## Implemented API endpoints

### GET /tasks

Retrieves all tasks from PostgreSQL. Returns a JSON array, including `[]` when the table has no records.

```http
GET http://localhost:8080/tasks
```

### POST /tasks

Creates a task from a JSON request body and returns the saved entity, including its generated ID.

```http
POST http://localhost:8080/tasks
Content-Type: application/json
```

Example body:

```json
{
  "title": "Learn Spring Boot",
  "description": "Build my first database-backed REST API",
  "completed": false
}
```

Example response (ID will vary):

```json
{
  "id": 1,
  "title": "Learn Spring Boot",
  "description": "Build my first database-backed REST API",
  "completed": false
}
```

Another test task:

```json
{
  "title": "Learn Docker Compose",
  "description": "Configure a multi-container application with Spring Boot and PostgreSQL",
  "completed": true
}
```

## Data model

The `Task` JPA entity has:

- `id`: `Long`, generated primary key
- `title`: `String`
- `description`: `String`
- `completed`: `boolean`

The entity uses JPA annotations including `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, and `@Column`.

## Tests and persistence verification

Run Maven tests through the development container:

```sh
docker compose run --rm spring-dev sh ./mvnw test
```

Manual verification completed:

1. `POST /tasks` successfully created a record and returned its generated ID.
2. `GET /tasks` returned the stored record.
3. After stopping and restarting the containers, `GET /tasks` still returned the record.

This confirms that task data persists across container restarts using the named PostgreSQL volume. Avoid `docker compose down -v` unless you intentionally want to delete the named volumes and their data.

## Stop services

```sh
docker compose down
```

This stops and removes the Compose containers and network without deleting named volumes.

## Next steps

- [x] Configure Spring Boot and Docker Compose development environment
- [x] Connect PostgreSQL and verify Hibernate-generated schema
- [x] Implement `TaskRepository` and `TaskService`
- [x] Implement database-backed `GET /tasks`
- [x] Implement `POST /tasks` and verify persistence
- [x] Confirm data survives container restarts
- [ ] Implement `GET /tasks/{id}` with missing-record handling
- [ ] Implement task update and delete endpoints
- [ ] Add request validation and consistent API error responses
- [ ] Add automated service and API tests
- [ ] Package and run the application JAR in a production-style Docker image
- [ ] Explore multi-stage Docker builds
- [ ] Introduce database migrations and production-appropriate configuration
- [ ] Add GitHub Actions CI/CD

## Development approach

This is a learning-first project: write the code, understand the layers, test behavior, and make architectural choices deliberately. The goal is to grow the project into a maintainable portfolio example rather than merely finish a tutorial.
