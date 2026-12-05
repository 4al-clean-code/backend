# Clean Code Backend

API Spring Boot 4 (Maven).

## Calendrier de revue

La date fournie à `CalendarDueDatePolicy` compte comme jour 1. Une fiche de niveau 2 est donc due aux jours 2, 4, 6, etc.
Il reste à confirmer avec le professeur si ce calendrier commence à la création de chaque fiche ou à une date commune.

## Prérequis

- Java 25 ou plus récent (`java -version`)
- Maven 3.6.3 ou plus récent (`mvn -v`)
- Docker et Docker Compose (optionnel, pour lancer via Docker)

## Lancer l'application

```bash
mvn spring-boot:run
```

L'API répond sur http://localhost:8080 (`GET /` renvoie `Hello World`).

Port 8080 déjà pris ? Changer le port :

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## Lancer les tests

```bash
mvn test
```

## Couverture de code

Le rapport JaCoCo est généré à chaque `mvn test` :

- HTML : `target/site/jacoco/index.html`
- XML (pour la CI) : `target/site/jacoco/jacoco.xml`

## Lancer avec Docker

```bash
docker compose up --build
```

L'API répond sur http://localhost:8080. Pour un autre port :

```bash
BACKEND_PORT=8081 docker compose up --build
```
