# Clean Code Backend

API REST Spring Boot 4 (Maven) du projet « Revue de code espacée ». Elle respecte le contrat `Swagger.yaml` fourni avec l'énoncé.

Front associé : https://github.com/4al-clean-code/frontend

## Prérequis

- Java 25 ou plus récent (`java -version`)
- Maven 3.6.3 ou plus récent (`mvn -v`)
- Docker et Docker Compose (optionnel, pour lancer via Docker)

## Installer

```bash
git clone https://github.com/4al-clean-code/backend.git
cd backend
mvn install -DskipTests
```

## Lancer l'application

```bash
mvn spring-boot:run
```

L'API répond sur http://localhost:8080 :

- Swagger UI : http://localhost:8080/swagger-ui/index.html
- Contrat OpenAPI généré : http://localhost:8080/v3/api-docs

Port 8080 déjà pris ? Changer le port :

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Application complète (back + front)

1. Lancer ce backend (`mvn spring-boot:run`, port 8080).
2. Cloner et lancer le [front](https://github.com/4al-clean-code/frontend) (`npm install && npm run dev`, port 5173).
3. Ouvrir http://localhost:5173.

Le CORS accepte toutes les origines par défaut : n'importe quel front peut appeler l'API.

## Configuration

| Propriété / variable | Défaut | Rôle |
|---|---|---|
| `DB_PATH` | `./data/revue-de-code.db` | Fichier SQLite (créé au démarrage) |
| `cors.allowed-origin-patterns` | `*` | Origines autorisées à appeler l'API (ex. `http://localhost:*`) |
| `server.port` | `8080` | Port HTTP |

Exemple : `mvn spring-boot:run -Dspring-boot.run.arguments=--cors.allowed-origin-patterns=http://localhost:*`

## Planification des revues (bonus 1)

Une fiche est proposée en revue quand le délai de son niveau est écoulé depuis sa dernière revue (`LastReviewDueDatePolicy`) : 1, 2, 3, 5, 8 puis 13 jours. Une fiche jamais revue est proposée tout de suite. Le calendrier commun (`CalendarDueDatePolicy`) reste disponible mais n'est plus branché.

## Endpoints

| Méthode | Route | Rôle |
|---|---|---|
| `GET` | `/metrics` | Liste des métriques et de leur sens de comparaison |
| `GET` | `/cards?tags=a&tags=b` | Liste des fiches, filtrées par au moins un des tags |
| `POST` | `/cards` | Crée une fiche au niveau 1 |
| `POST` | `/review-sessions` | Démarre la session du jour (une seule par date) |
| `POST` | `/cards/{cardId}/evaluation` | Évalue une mesure sans modifier la fiche |
| `PATCH` | `/cards/{cardId}/review` | Enregistre la revue et met à jour le niveau |

## Codes d'erreur

Toutes les erreurs renvoient `{"message": "..."}` :

- `400` : données invalides, métrique inconnue, fiche non proposée ou déjà revue dans la session
- `404` : fiche introuvable, route inconnue
- `405` / `415` : méthode ou `Content-Type` non supportés
- `409` : une session existe déjà pour cette date
- `500` : erreur inattendue (détail uniquement dans les logs)

## Lancer les tests

```bash
mvn test
```

| Suite | Emplacement | Ce qui est testé |
|---|---|---|
| Domaine | `src/test/.../domain` | Règles métier pures : niveaux, écarts, seuils, calendrier, session |
| Application | `src/test/.../application` | Cas d'usage avec des dépôts en mémoire (`application/fake`) |
| REST | `RestControllerTest` | Contrat HTTP : routes, JSON, codes d'erreur, CORS |
| Persistance | `Sqlite*RepositoryTest` | Adaptateurs SQLite sur une base temporaire |
| Intégration | `InfrastructureIntegrationTest` | Parcours complet via HTTP, persistance après redémarrage |
| Architecture | `HexagonalArchitectureTest` | Règles de dépendance entre couches (ArchUnit) |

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

La base SQLite est conservée dans `./data` (volume monté).