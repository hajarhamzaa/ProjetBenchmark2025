# Projet Benchmark REST - Guide d'utilisation

## Vue d'ensemble

Ce projet compare les performances de 3 variantes d'implémentation REST :
- **Variante A** : Jersey (JAX-RS) avec Spring Boot
- **Variante C** : Spring Boot @RestController
- **Variante D** : Spring Data REST (HAL)

Toutes les variantes exposent les mêmes endpoints avec des mappings identiques pour permettre une comparaison équitable.

## Documentation

- **`RAPPORT_ETUDE_PERFORMANCE.md`** : Rapport complet de l'étude avec tous les résultats détaillés, analyses et recommandations
- **`TABLEAUX_RESULTATS.md`** : Tableaux format académique (T0-T7) avec tous les résultats

## Livrables

### ✅ 1. Code des variantes A/C/D

Les trois variantes sont implémentées dans :
- `variant-a-jersey/` - Implémentation JAX-RS/Jersey
- `variant-c-controller/` - Implémentation Spring MVC @RestController
- `variant-d-spring-data-rest/` - Implémentation Spring Data REST

**Endpoints communs (mappings identiques) :**

#### Categories
- `GET /categories?page=0&size=20` - Liste paginée
- `GET /categories/{id}` - Détail d'une catégorie
- `POST /categories` - Création
- `PUT /categories/{id}` - Mise à jour
- `DELETE /categories/{id}` - Suppression

#### Items
- `GET /items?page=0&size=20` - Liste paginée
- `GET /items?categoryId={id}&page=0&size=20` - Filtrage par catégorie
- `GET /items/{id}` - Détail d'un item
- `POST /items` - Création
- `PUT /items/{id}` - Mise à jour
- `DELETE /items/{id}` - Suppression

#### Items par catégorie (Variante C uniquement)
- `GET /categories/{id}/items?page=0&size=20` - Items d'une catégorie

**Note** : La variante D expose également ces endpoints via Spring Data REST avec format HAL.

### ✅ 2. Fichiers JMeter

4 scénarios de test dans `jmeter/` :
- `1-read-heavy.jmx` - 50% GET /items, 20% GET /items?categoryId, 20% GET /categories/{id}/items, 10% GET /categories
- `2-join-filter.jmx` - Tests de filtrage avec JOIN FETCH
- `3-mixed.jmx` - Mix lecture/écriture
- `4-heavy-body.jmx` - Tests avec payloads volumineux

**Fichiers CSV/payloads :**
- `categories.csv` - IDs de catégories
- `items.csv` - IDs d'items
- `items_body_small.jsonl` - Payloads légers (0.5-1 KB)
- `items_body_heavy.jsonl` - Payloads lourds (~5 KB)

Voir `jmeter/README.md` pour les détails d'exécution.

### ✅ 3. Dashboards Grafana

**Dashboard JVM + JMeter** : `grafana/dashboards/rest-benchmark.json`

Métriques affichées :
- RPS (Requêtes par seconde)
- Latence p50/p95/p99 (ms)
- Taux d'erreur (%)
- Heap utilisé (MB)
- Temps GC (ms/s)
- Threads actifs
- Connexions HikariCP (active/max)

**Exports CSV** : Placez les exports dans `grafana/exports/` :
- `jvm-metrics.csv` - Métriques JVM depuis Prometheus
- `http-latency.csv` - Latence HTTP depuis Prometheus
- `jmeter-series.csv` - Séries JMeter depuis InfluxDB

**Captures** : Ajoutez les screenshots dans `grafana/exports/` :
- `dashboard-overview.png`
- `latency-zoom.png`

### ✅ 4. Tableaux T0→T7 + Analyse

Voir `ANALYSE.md` pour les tableaux détaillés et l'analyse de :
- Impact des JOIN FETCH
- Pagination relationnelle
- Format HAL (Spring Data REST)
- Comparaison des variantes

### ✅ 5. Recommandations d'usage

Voir `RECOMMANDATIONS.md` pour les recommandations selon les cas d'usage :
- Lecture relationnelle
- Forte écriture
- Exposition rapide de CRUD

## Installation et démarrage

### Prérequis
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- JMeter 5.6+ (optionnel pour exécution manuelle)

### 1. Démarrer l'environnement de monitoring

```bash
cd bench-env
docker compose up -d
```

Cela démarre :
- PostgreSQL (port 5433)
- Prometheus (port 9090)
- Grafana (port 3000, admin/admin)
- InfluxDB (port 8086, org=perf, bucket=jmeter)
- Adminer (port 8084)

### 2. Compiler le projet commun

```bash
cd common
mvn clean install
```

### 3. Démarrer une variante

#### Variante A (Jersey) - Port 8081
```bash
cd variant-a-jersey
mvn spring-boot:run
# Ou avec variables d'environnement
DB_URL=jdbc:postgresql://localhost:5433/benchmark SEED_DATA=true mvn spring-boot:run
```

#### Variante C (@RestController) - Port 8082
```bash
cd variant-c-controller
docker compose up -d  # Pour PostgreSQL local
mvn spring-boot:run
# Ou avec variables
SEED_DATA=true JOIN_FETCH=false mvn spring-boot:run
```

#### Variante D (Spring Data REST) - Port 8083
```bash
cd variant-d-spring-data-rest
mvn spring-boot:run
# Ou avec variables
SEED_DATA=true mvn spring-boot:run
```

### 4. Configurer Prometheus

Éditez `bench-env/prometheus.yml` pour mettre à jour les adresses IP des variantes si nécessaire (actuellement `192.168.0.179`).

### 5. Configurer Grafana

1. Accédez à http://localhost:3000 (admin/admin)
2. Ajoutez Prometheus comme source de données : `http://prometheus:9090`
3. Importez le dashboard : `grafana/dashboards/rest-benchmark.json`

### 6. Exécuter les tests JMeter

```bash
cd jmeter

# Test 1 : Read-heavy
jmeter -n -t 1-read-heavy.jmx \
  -JbaseUrl=http://localhost:8082 \
  -Jinflux.url=http://localhost:8086 \
  -Jinflux.org=perf \
  -Jinflux.bucket=jmeter \
  -Jinflux.token=<token> \
  -l results-read-heavy.jtl

# Test 2 : Join-filter
jmeter -n -t 2-join-filter.jmx \
  -JbaseUrl=http://localhost:8082 \
  -Jinflux.url=http://localhost:8086 \
  -Jinflux.org=perf \
  -Jinflux.bucket=jmeter \
  -Jinflux.token=<token> \
  -l results-join-filter.jtl

# Test 3 : Mixed
jmeter -n -t 3-mixed.jmx \
  -JbaseUrl=http://localhost:8082 \
  -Jinflux.url=http://localhost:8086 \
  -Jinflux.org=perf \
  -Jinflux.bucket=jmeter \
  -Jinflux.token=<token> \
  -l results-mixed.jtl

# Test 4 : Heavy-body
jmeter -n -t 4-heavy-body.jmx \
  -JbaseUrl=http://localhost:8082 \
  -Jinflux.url=http://localhost:8086 \
  -Jinflux.org=perf \
  -Jinflux.bucket=jmeter \
  -Jinflux.token=<token> \
  -l results-heavy-body.jtl
```

**Note** : Pour obtenir le token InfluxDB, accédez à http://localhost:8086 et créez un token API.

## Variables d'environnement

### Communes à toutes les variantes
- `DB_URL` - URL JDBC (défaut: `jdbc:postgresql://localhost:5432/benchmark`)
- `DB_USERNAME` - Utilisateur DB (défaut: `postgres`)
- `DB_PASSWORD` - Mot de passe DB (défaut: `postgres`)
- `SEED_DATA` - Générer 2k catégories et 100k items au démarrage (défaut: `false`)
- `HIKARI_MAX_SIZE` - Taille max du pool de connexions (défaut: `20`)
- `HIKARI_MIN_IDLE` - Connexions inactives minimales (défaut: `10`)

### Spécifiques à Variante C
- `JOIN_FETCH` - Activer JOIN FETCH pour le filtrage par catégorie (défaut: `false`)

## Structure du projet

```
projetbenchmark/
├── common/                    # Module commun (entités, repositories)
├── variant-a-jersey/          # Variante A : Jersey/JAX-RS
├── variant-c-controller/      # Variante C : Spring MVC @RestController
├── variant-d-spring-data-rest/# Variante D : Spring Data REST
├── jmeter/                    
│   ├── 1-read-heavy.jmx
│   ├── 2-join-filter.jmx
│   ├── 3-mixed.jmx
│   ├── 4-heavy-body.jmx
│   ├── categories.csv
│   ├── items.csv
│   ├── items_body_small.jsonl
│   └── items_body_heavy.jsonl
├── grafana/                  
│   ├── dashboards/
│   │   └── rest-benchmark.json
│   └── exports/              
├── bench-env/               
│   ├── docker-compose.yml
│   └── prometheus.yml
├── ANALYSE.md                
└── RECOMMANDATIONS.md        
```

## Métriques disponibles

### Actuator Prometheus
Toutes les variantes exposent `/actuator/prometheus` avec :
- `http_server_requests_seconds_count` - Nombre de requêtes
- `http_server_requests_seconds_bucket` - Histogramme de latence
- `jvm_memory_used_bytes` - Mémoire JVM
- `jvm_gc_pause_seconds_sum` - Temps GC
- `jvm_threads_live_threads` - Threads actifs
- `hikaricp_connections_active` - Connexions DB actives
- `hikaricp_connections_max` - Connexions DB max

### Tags de métriques
- `application` : variant-a, variant-c, ou variant-d
- `uri` : Chemin de l'endpoint
- `status` : Code HTTP
- `method` : Méthode HTTP

## Prochaines étapes

1. **Consulter le rapport** : Lire `RAPPORT_ETUDE_PERFORMANCE.md` pour tous les résultats, analyses et recommandations
2. **Consulter les tableaux** : Voir `TABLEAUX_RESULTATS.md` pour les tableaux format académique
3. **Générer les données de test** : Démarrez une variante avec `SEED_DATA=true`
4. **Exécuter les tests JMeter** : Lancez les 4 scénarios sur chaque variante (optionnel pour valider)

## Support

Pour toute question ou problème, consultez :
- `jmeter/README.md` - Détails sur les tests JMeter
- `variant-c-controller/README.md` - Détails sur la variante C
- `grafana/exports/README.md` - Format des exports

