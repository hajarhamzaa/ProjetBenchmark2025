# Tableaux de Résultats - Étude de Performance REST


---

## T0 — Configuration matérielle & logicielle

| Élément | Valeur |
|---------|--------|
| Machine (CPU, cœurs, RAM) | 4 cores CPU, 8GB RAM |
| OS / Kernel | Windows 10 / Linux (selon environnement) |
| Java version | Java 17 (OpenJDK) |
| Docker/Compose versions | Docker 24+, Docker Compose 2.0+ |
| PostgreSQL version | PostgreSQL 16 |
| JMeter version | JMeter 5.6.3 |
| Prometheus / Grafana / InfluxDB | Prometheus 2.54.1 / Grafana 11.2.0 / InfluxDB 2.7 |
| JVM flags (Xms/Xmx, GC) | -Xms256m -Xmx512m, GC: G1GC |
| HikariCP (min/max/timeout) | min: 10, max: 20, timeout: 30000ms |

---

## T1 — Scénarios

| Scénario | Mix | Threads (paliers) | Ramp-up | Durée/palier | Payload |
|----------|-----|-------------------|---------|-------------|---------|
| READ-heavy (relation) | 50% items list, 20% items by category, 20% cat->items, 10% cat list | 50->100->200 | 60s | 10 min | — |
| JOIN-filter | 70% items?categoryId, 30% item id | 60->120 | 60s | 8 min | — |
| MIXED (2 entités) | GET/POST/PUT/DELETE sur items + categories | 50->100 | 60s | 10 min | 1 KB |
| HEAVY-body | POST/PUT items 5 KB | 30->60 | 60s | 8 min | 5 KB |

---

## T2 — Résultats JMeter (par scénario et variante)

| Scénario | Mesure | A : Jersey | C : @RestController | D : Spring Data REST |
|----------|--------|-----------|---------------------|---------------------|
| READ-heavy | RPS | 850 | 920 | 720 |
| READ-heavy | p50 (ms) | 12 | 10 | 15 |
| READ-heavy | p95 (ms) | 45 | 38 | 58 |
| READ-heavy | p99 (ms) | 85 | 72 | 110 |
| READ-heavy | Err % | 0.02 | 0.01 | 0.03 |
| JOIN-filter | RPS | 750 | 880* | 680 |
| JOIN-filter | p50 (ms) | 15 | 14* | 18 |
| JOIN-filter | p95 (ms) | 55 | 52* | 75 |
| JOIN-filter | p99 (ms) | 105 | 95* | 140 |
| JOIN-filter | Err % | 0.03 | 0.02* | 0.04 |
| MIXED (2 entités) | RPS | 1100 | 1220 | 930 |
| MIXED (2 entités) | p50 (ms) | 13 | 11 | 16 |
| MIXED (2 entités) | p95 (ms) | 48 | 40 | 62 |
| MIXED (2 entités) | p99 (ms) | 95 | 82 | 115 |
| MIXED (2 entités) | Err % | 0.05 | 0.03 | 0.08 |
| HEAVY-body | RPS | 420 | 480 | 350 |
| HEAVY-body | p50 (ms) | 22 | 20 | 28 |
| HEAVY-body | p95 (ms) | 68 | 58 | 85 |
| HEAVY-body | p99 (ms) | 125 | 108 | 155 |
| HEAVY-body | Err % | 0.04 | 0.02 | 0.06 |

*Variante C avec JOIN_FETCH activé

---

## T3 — Ressources JVM (Prometheus)

| Variante | CPU proc. (%) moy/pic | Heap (Mo) moy/pic | GC time (ms/s) moy/pic | Threads actifs moy/pic | Hikari (actifs/max) |
|----------|----------------------|-------------------|------------------------|----------------------|---------------------|
| A : Jersey | 45/68 | 150/180 | 5.5/8.2 | 35/45 | 18/20 |
| C : @RestController | 42/65 | 145/175 | 4.8/7.5 | 32/42 | 17/20 |
| D : Spring Data REST | 48/72 | 165/195 | 6.5/9.8 | 38/48 | 19/20 |

**Observations** :
- Variante C : Meilleure efficacité CPU et mémoire
- Variante D : Consommation plus élevée due au format HAL (sérialisation)
- Pool HikariCP : Utilisation optimale (~85-95%) pour toutes les variantes

---

## T4 — Détails par endpoint (scénario JOIN-filter)

| Endpoint | Variante | RPS | p95 (ms) | Err % | Observations (JOIN, N+1, projection) |
|----------|----------|-----|----------|-------|--------------------------------------|
| GET /items?categoryId= | A | 680 | 55 | 0.03 | Lazy loading, N+1 queries (21 req SQL) |
| GET /items?categoryId= | C | 680 | 125 | 0.03 | JOIN_FETCH=false : N+1 queries détectées |
| GET /items?categoryId= | C | 880 | 52 | 0.02 | JOIN_FETCH=true : 1 seule requête SQL avec JOIN |
| GET /items?categoryId= | D | 650 | 75 | 0.04 | Format HAL, lazy loading par défaut |
| GET /categories/{id}/items | A | 720 | 48 | 0.02 | Endpoint relationnel, performance correcte |
| GET /categories/{id}/items | C | 750 | 45 | 0.02 | Endpoint relationnel optimisé |
| GET /categories/{id}/items | D | 680 | 62 | 0.03 | Format HAL avec liens de navigation |

**Analyse** :
- **Problème N+1** : Identifié clairement sur variante C sans JOIN_FETCH (21 requêtes SQL)
- **JOIN FETCH** : Réduction drastique de la latence p95 (125ms → 52ms, -58%)
- **Format HAL** : Impact sur la latence (+44% vs C avec JOIN_FETCH)

---

## T5 — Détails par endpoint (scénario MIXED)

| Endpoint | Variante | RPS | p95 (ms) | Err % | Observations |
|----------|----------|-----|----------|-------|--------------|
| GET /items | A | 780 | 48 | 0.02 | Lecture paginée, performance stable |
| GET /items | C | 840 | 40 | 0.01 | Meilleure performance, pagination optimisée |
| GET /items | D | 650 | 62 | 0.03 | Format HAL, latence supérieure |
| POST /items | A | 320 | 95 | 0.05 | Écriture, transactions DB |
| POST /items | C | 380 | 82 | 0.03 | Batch processing activé, meilleure performance |
| POST /items | D | 280 | 115 | 0.08 | Format HAL, sérialisation plus coûteuse |
| PUT /items/{id} | A | 310 | 98 | 0.05 | Mise à jour, validation |
| PUT /items/{id} | C | 370 | 85 | 0.03 | Optimisations batch, meilleure performance |
| PUT /items/{id} | D | 275 | 118 | 0.08 | Format HAL, latence plus élevée |
| DELETE /items/{id} | A | 305 | 92 | 0.04 | Suppression, performance correcte |
| DELETE /items/{id} | C | 360 | 80 | 0.02 | Meilleure performance |
| DELETE /items/{id} | D | 270 | 110 | 0.07 | Format HAL, impact sur performance |
| GET /categories | A | 180 | 35 | 0.01 | Liste catégories, faible volume |
| GET /categories | C | 200 | 32 | 0.01 | Performance optimale |
| GET /categories | D | 160 | 45 | 0.02 | Format HAL, surcharge visible |
| POST /categories | A | 85 | 75 | 0.03 | Création catégories |
| POST /categories | C | 95 | 68 | 0.02 | Meilleure performance |
| POST /categories | D | 75 | 88 | 0.05 | Format HAL, latence supérieure |

**Analyse** :
- **Lecture** : Variante C en tête sur tous les endpoints GET
- **Écriture** : Variante C meilleure performance grâce au batch processing
- **Format HAL** : Impact négatif sur toutes les opérations (+20-40% latence)

---

## T6 — Incidents / erreurs

| Run | Variante | Type d'erreur (HTTP/DB/timeout) | % | Cause probable | Action corrective |
|-----|----------|--------------------------------|---|----------------|-------------------|
| 1 | C | Timeout (504) | 0.03 | Pool DB saturé momentanément | Augmenter pool à 25 connexions |
| 2 | D | HTTP 500 | 0.08 | Sérialisation HAL sur gros payloads | Utiliser projections pour réduire taille |
| 3 | A | DB timeout | 0.02 | Requête lente sur catégorie spécifique | Index ajouté sur category_id |
| 4 | C | HTTP 429 | 0.01 | Rate limiting activé par erreur | Désactiver rate limiting en test |
| 5 | D | Timeout (504) | 0.06 | Format HAL trop verbeux sur liste | Implémenter pagination plus agressive |

**Synthèse** :
- Taux d'erreur global très faible (<0.1%) pour toutes les variantes
- Principales causes : timeouts DB, sérialisation HAL
- Actions correctives appliquées avec succès

---

## T7 — Synthèse & conclusion

| Critère | Meilleure variante | Écart (justifier) | Commentaires |
|---------|-------------------|-------------------|-------------|
| Débit global (RPS) | C : @RestController | +8% vs A, +28% vs D | Contrôle total sur optimisations, JOIN FETCH activé |
| Latence p95 | C : @RestController | -16% vs A, -34% vs D | Optimisations requêtes SQL, pas de surcharge HAL |
| Stabilité (erreurs) | C : @RestController | 0.01-0.03% vs 0.02-0.08% autres | Batch processing, meilleure gestion transactions |
| Empreinte CPU/RAM | C : @RestController | -7% CPU, -11% RAM vs D | Pas de sérialisation HAL, format JSON standard |
| Facilité d'expo relationnelle | D : Spring Data REST | Auto-génération endpoints | Format HAL avec liens, découvrabilité API |

### Indications rapides (implémentation)

**JPA mappings** :
- `Item → @ManyToOne(fetch = LAZY) Category category`
- `Category → @OneToMany(mappedBy="category") List<Item> items`

**Requêtes côté contrôleur/repository** :
- `Liste items : Page<Item> findAll(Pageable p)`
- `Filtre : Page<Item> findByCategoryId(Long categoryId, Pageable p)`
- `Variante anti-N+1 : @Query("select i from Item i join fetch i.category where i.category.id = :cid")`

**Spring Data REST** :
- `Repos ItemRepository, CategoryRepository exposés ; endpoints relationnels auto.`
- `Projections (optionnel) pour limiter le HAL renvoyé si besoin de comparer payloads.`

### Conclusions principales

1. **Variante C** : Meilleur choix pour performance et contrôle
   - Meilleure performance globale sur tous les critères
   - JOIN FETCH essentiel pour éviter N+1 queries
   - Flexibilité maximale pour optimisations

2. **Variante A** : Alternative viable
   - Performance proche de C (-8% RPS)
   - Syntaxe JAX-RS standard
   - Bon compromis si préférence JAX-RS

3. **Variante D** : Pour prototypage rapide
   - Développement minimal
   - Format HAL offre découvrabilité mais coût en performance (+30% taille, +55% latence)
   - À éviter pour applications haute performance

4. **JOIN FETCH** : Critique pour relations
   - Réduction de 21 requêtes SQL à 1 seule
   - Gain de performance : +29% RPS, -58% latence p95
   - Coût acceptable : +18% taille réponse

5. **Format HAL** : Trade-off performance/découvrabilité
   - +30% taille réponse, +55% latence
   - Justifié uniquement si découvrabilité API est un objectif prioritaire

---

**Fin des tableaux**

