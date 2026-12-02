# Atelier Eureka

Projet de microservices Spring Boot autour d'Eureka : `candidat` (8081), `job` (8082) et `canditature` (8085). Le service `canditature` utilise OpenFeign avec les noms Eureka `CANDIDAT` et `JOB` ; aucun hôte ni port des fournisseurs n'est codé dans les clients.

## Démarrage

Utiliser Java 17. Démarrer Eureka (`8761`), puis `candidat` et `job`, et enfin `canditature`. Le service `job` utilise H2 par défaut (sans configuration IntelliJ supplémentaire). Pour MySQL, activer le profil `mysql` après avoir initialisé `job_db` avec `job\job_db.sql`.

Les projets backend et les consignes détaillées sont dans `codeSource_correctionProsit\codeSource_correctionProsit\backend\backend\microservices`. Un guide de démarrage Windows est disponible dans `codeSource_correctionProsit\README_DEMARRAGE.md`.

## API candidature

Base URL : `http://localhost:8085/mic3/candidature`.
Swagger UI : [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html) (spécification OpenAPI : `/v3/api-docs`).

- `GET /candidat/{id}` : vérifie la communication Feign vers CANDIDAT.
- `GET /applications?candidateId={id}&jobId={id}` : liste filtrable.
- `GET /applications/{id}` : candidature enrichie avec candidat et job.
- `POST /applications` : postule à un job.
- `PUT /applications/{id}` : met à jour la motivation et/ou la date.
- `DELETE /applications/{id}` : retire la candidature.

Le POST et les endpoints de consultation renvoient une candidature enrichie avec `candidate` (adresse comprise) et `job` (catégorie comprise). Exemple de création :

```json
{
  "candidateId": 1,
  "jobId": 1,
  "motivation": "Mon expérience correspond aux exigences du poste."
}
```

La date est fixée au jour courant si elle est omise. Les erreurs distantes sont traduites en réponses HTTP : `404` ressource distante absente, `409` job indisponible ou candidature en doublon, `502` réponse distante illisible et `503` service distant indisponible. Candidature stocke ses données dans sa base H2 indépendante.

## Équipe

- Douaa Ben Rejab
- Maryem Bdira Filali
- Manel Hosni
- Mahdi Ben Fattoum
