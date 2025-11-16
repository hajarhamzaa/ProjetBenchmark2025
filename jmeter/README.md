### JMeter plans

Ce dossier contient 4 scénarios (.jmx) et les CSV d'ids/payloads.

Scénarios:
- `1-read-heavy.jmx`
- `2-join-filter.jmx`
- `3-mixed.jmx`
- `4-heavy-body.jmx`

CSV attendus:
- `categories.csv` — une colonne `id`
- `items.csv` — une colonne `id`
- `items_body_small.jsonl` — lignes JSON (0.5–1 KB)
- `items_body_heavy.jsonl` — lignes JSON (~5 KB)

Exécution (InfluxDB v2 backend):

```
jmeter -n -t 1-read-heavy.jmx -JbaseUrl=http://localhost:8082 -Jinflux.url=http://localhost:8086 -Jinflux.org=perf -Jinflux.bucket=jmeter -Jinflux.token=<token>
```

Bonnes pratiques: activer `Backend Listener -> InfluxDB2`, désactiver les listeners visuels pendant le run, paramétrer `HTTP Request Defaults` avec l'URL du service testé.


