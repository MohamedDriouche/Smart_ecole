# Smart University — deux microservices Spring Boot

Deux applications Maven indépendantes, sans Gateway, sans Eureka et sans Docker :
- `academic-service` (8081) : étudiants, modules, prérequis et notes.
- `registration-service` (8082) : inscriptions. Il appelle Academic Service directement en REST.

Java 17, Spring Boot 3.5.7, Spring Web, Spring Data JPA, PostgreSQL Aiven.

## Architecture et données
Le client appelle directement les deux services. Registration Service utilise HTTP/REST pour consulter les étudiants, les modules et l'éligibilité dans Academic Service.
Les deux applications utilisent la même base Aiven, mais des schémas PostgreSQL séparés (`academic` et `registration`). Chaque service ne manipule que ses propres tables.

## Configuration Aiven
Dans IntelliJ : Run > Edit Configurations > Environment variables. Ajouter les cinq variables suivantes dans les deux configurations :

```text
AIVEN_HOST=your-host.aivencloud.com
AIVEN_PORT=your-port
AIVEN_DATABASE=defaultdb
AIVEN_USER=avnadmin
AIVEN_PASSWORD=your-password
```

Le port est celui fourni par Aiven. La connexion utilise `sslmode=require`.
`ACADEMIC_SERVICE_URL` est facultative et vaut par défaut `http://localhost:8081`.
Le fichier `.env.example` est un modèle : Java ne charge pas automatiquement un fichier `.env`.
Ne publiez jamais le mot de passe.

## Démarrage
Dans un premier terminal :
```bash
cd academic-service
mvn spring-boot:run
```
Dans un second :
```bash
cd registration-service
mvn spring-boot:run
```
Démarrer Academic Service avant Registration Service. Les schémas sont créés automatiquement au démarrage.

## Test rapide avec curl
1. Créer un étudiant :
```bash
curl -X POST http://localhost:8081/api/academic/students -H "Content-Type: application/json" -d '{"firstName":"Amina","lastName":"El Mansouri","email":"amina@ensa.example"}'
```
2. Créer un module :
```bash
curl -X POST http://localhost:8081/api/academic/courses -H "Content-Type: application/json" -d '{"code":"GI501","title":"Architecture logicielle","capacity":2}'
```
3. Créer un second module qui servira de prérequis :
```bash
curl -X POST http://localhost:8081/api/academic/courses -H "Content-Type: application/json" -d '{"code":"GI401","title":"Programmation avancée","capacity":30}'
```
4. Ajouter un prérequis au module GI501 (remplacer les identifiants par ceux renvoyés) :
```bash
curl -X POST http://localhost:8081/api/academic/courses/ID_GI501/prerequisites/ID_GI401
```
5. Ajouter une note à l'étudiant pour GI401 :
```bash
curl -X POST http://localhost:8081/api/academic/students/ID_ETUDIANT/grades -H "Content-Type: application/json" -d '{"courseId":ID_GI401,"value":14.5}'
```
Une note supérieure ou égale à 10/20 valide le prérequis.
6. Inscrire l'étudiant :
```bash
curl -X POST http://localhost:8082/api/registrations -H "Content-Type: application/json" -d '{"studentId":ID_ETUDIANT,"courseId":ID_GI501}'
```
Réponse attendue : HTTP 201, statut `CONFIRMED`.

## Endpoints

### Academic Service — http://localhost:8081
| Méthode | URL | Action |
|---|---|---|
| POST | `/api/academic/students` | Créer étudiant |
| GET | `/api/academic/students` | Lister étudiants |
| GET | `/api/academic/students/{id}` | Consulter étudiant |
| POST | `/api/academic/courses` | Créer module |
| GET | `/api/academic/courses` | Lister modules |
| GET | `/api/academic/courses/{id}` | Consulter module |
| POST | `/api/academic/courses/{id}/prerequisites/{prerequisiteId}` | Ajouter prérequis |
| POST | `/api/academic/students/{id}/grades` | Ajouter note |
| GET | `/api/academic/students/{id}/eligibility/{courseId}` | Vérifier prérequis |

### Registration Service — http://localhost:8082
| Méthode | URL | Action |
|---|---|---|
| POST | `/api/registrations` | Inscrire étudiant |
| GET | `/api/registrations` | Lister inscriptions |
| GET | `/api/registrations/{id}` | Consulter inscription |
| DELETE | `/api/registrations/{id}` | Annuler inscription |

## Scénarios pédagogiques
| Situation | Résultat attendu |
|---|---|
| Étudiant et module existants, prérequis validés, place disponible | 201 CONFIRMED |
| Étudiant inexistant / module inexistant | 404 |
| Prérequis absent ou note < 10/20 | 409 PREREQUISITE_NOT_MET |
| Double inscription | 409 ALREADY_REGISTERED |
| Capacité atteinte | 409 COURSE_FULL |
| Academic Service arrêté | 503 ACADEMIC_SERVICE_UNAVAILABLE |

## Limites volontaires de cette première version
Pas d'authentification, de retry, de circuit breaker, de configuration centralisée ni de tracing : ces sujets seront ajoutés progressivement dans les chapitres suivants. Le contrôle de capacité est volontairement simple ; une forte concurrence nécessiterait une stratégie transactionnelle plus robuste.
