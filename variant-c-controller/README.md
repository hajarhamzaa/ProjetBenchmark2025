### Variante C — Spring Boot @RestController

Run local Postgres via Docker, package and start the app.

Commands:

```bash
docker compose up -d
mvn -q -DskipTests -pl variant-c-controller -am package
java -jar target/variant-c-controller-0.1.0-SNAPSHOT.jar
```

Env vars:

- `DB_URL` jdbc url (default `jdbc:postgresql://localhost:5432/benchmark`)
- `DB_USERNAME` (default `postgres`)
- `DB_PASSWORD` (default `postgres`)
- `SEED_DATA=true` to auto-générer 2k catégories et 100k items au démarrage
- `JOIN_FETCH=true` pour activer la requête JOIN FETCH du filtre

Endpoints principaux:

- `GET /items?page=&size=`
- `GET /items?categoryId=&page=&size=`
- `GET /items/{id}`
- `POST /items`, `PUT /items/{id}`, `DELETE /items/{id}`
- `GET /categories?page=&size=`, `GET /categories/{id}`
- `POST /categories`, `PUT /categories/{id}`, `DELETE /categories/{id}`
- `GET /categories/{id}/items?page=&size=`

Metrics: `/actuator/prometheus`


