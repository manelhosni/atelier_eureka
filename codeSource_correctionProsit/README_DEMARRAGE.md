# Guide de Démarrage des Microservices et Corrections Apportées

## 🌐 URLs Importantes
* **Eureka Dashboard (Interface Web) :** [http://localhost:8761/](http://localhost:8761/)
* **Eureka Service URL (Enregistrement) :** `http://localhost:8761/eureka`
* **Candidat API / Swagger :** [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) (H2 Console: [http://localhost:8081/h2](http://localhost:8081/h2) - JDBC URL: `jdbc:h2:mem:candidatdb`)
* **Canditature API :** [http://localhost:8085/mic3/candidature/applications](http://localhost:8085/mic3/candidature/applications)
* **Canditature Swagger :** [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html)
* **Job API / Swagger :** [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
* **Meeting API / Swagger :** [http://localhost:8083/swagger-ui](http://localhost:8083/swagger-ui)
* **Notification API / Swagger :** [http://localhost:8084/swagger-ui](http://localhost:8084/swagger-ui)

---

## 🛠️ Corrections et Améliorations Apportées au Projet

1. **Création d'un script de lancement direct pour Eureka Server (`demarrer-eureka.bat`) :**
   * Détecte automatiquement votre JDK 17 (`C:\Users\manel\.jdks\ms-17.0.17`).
   * Lance immédiatement le fichier JAR déjà compilé sans avoir besoin d'installer Maven au préalable.

2. **Création d'un Menu Lanceur interactif (`demarrer-microservices.bat`) :**
   * Permet de lancer chaque microservice dans sa propre fenêtre en un seul clic.

3. **Correction de la base de données de `candidat` :**
   * `spring.datasource.url` était commenté, ce qui pouvait causer des erreurs ou générer une URL H2 dynamique inconnue.
   * Configuré avec `jdbc:h2:mem:candidatdb;DB_CLOSE_DELAY=-1` pour un accès direct et garanti à la console H2 (`http://localhost:8081/h2`).

4. **Ajout d'un mode de développement sans MySQL pour `job` :**
   * Sans profil précisé, `job` utilise H2 en mémoire et crée automatiquement son schéma (`application-dev.properties`), ce qui permet de le lancer directement depuis IntelliJ.
   * Pour utiliser MySQL, activez le profil `mysql` et initialisez la base avec `job\job_db.sql`.

5. **Ajout d'un POM agrégateur parent (`pom.xml`) :**
   * Placé dans `codeSource_correctionProsit/backend/backend/microservices/pom.xml`.
   * Permet à **IntelliJ IDEA** et **VS Code** de détecter les projets Spring Boot comme modules d'un même projet.

6. **Déploiement du Maven Wrapper (`mvnw.cmd`) :**
   * Copié dans `eureka-server`, `candidat`, `job` et la racine des microservices pour pouvoir exécuter les projets sans avoir Maven préinstallé dans le PATH Windows.

---

## 🚀 Comment Démarrer le Projet

### Méthode 1 : Avec les scripts 1-clic (Le plus simple)
1. **Démarrer Eureka en premier :**
   Double-cliquez sur `demarrer-eureka.bat`.
   Attendez l'affichage de Tomcat sur le port 8761 et ouvrez [http://localhost:8761/](http://localhost:8761/).
2. **Démarrer les autres services :**
   Double-cliquez sur `demarrer-microservices.bat` et choisissez le service à lancer (ex: 2 pour Candidat, 4 pour Job en mode H2, etc.).

### Méthode 2 : Dans IntelliJ IDEA
1. Ouvrez le dossier `codeSource_correctionProsit\codeSource_correctionProsit\backend\backend\microservices` dans IntelliJ IDEA.
2. IntelliJ détectera le nouveau `pom.xml` et chargera les modules.
3. Configurez le Project SDK et le JRE de lancement sur **Java 17** (File > Project Structure > SDK: `ms-17.0.17`).
4. Lancez `EurekaServerApplication` (Run ▶).
5. Lancez ensuite les autres applications (`CandidatApplication`, `JobApplication`, etc.).

Pour lancer `job` sans MySQL depuis IntelliJ, ouvrez `JobApplication` et choisissez un JDK 17; H2 est sélectionné automatiquement. Pour utiliser MySQL, démarrez-le, exécutez `job\job_db.sql`, puis ajoutez `--spring.profiles.active=mysql` dans **Program arguments**.

## Candidatures (port 8085)

Le service `canditature` possède sa base H2 et retrouve les fournisseurs via Eureka. Démarrez Eureka, candidat, job puis candidature. Pour le job en mode H2 sans MySQL, utilisez le choix 4 du lanceur; pour le mode demandé au workshop, démarrez MySQL puis utilisez le choix 5.

Swagger UI : `http://localhost:8085/swagger-ui.html` (OpenAPI : `http://localhost:8085/v3/api-docs`).

Endpoints sous `http://localhost:8085/mic3/candidature` :

* `GET /candidat/{id}` — appel de démonstration vers CANDIDAT.
* `GET /applications?candidateId={id}&jobId={id}` — liste, avec filtres facultatifs.
* `GET /applications/{id}` — détail enrichi (appels candidat et job).
* `POST /applications` — JSON : `candidateId`, `jobId`, `motivation` (obligatoires), `applicationDate` (facultative; défaut aujourd'hui).
* `PUT /applications/{id}` — envoyer `motivation`, `applicationDate`, ou les deux.
* `DELETE /applications/{id}` — suppression.

Une offre indisponible et une candidature en doublon renvoient `409`; un candidat ou job absent renvoie `404`; un service distant indisponible renvoie `503`; une réponse JSON distante illisible renvoie `502`. La date de candidature ne peut pas être future (`400`).
