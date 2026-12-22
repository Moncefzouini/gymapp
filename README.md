# GymApp

Site web de coaching fitness écrit entièrement en Java, sans JavaScript : programmes d'entraînement et menus générés par Google Gemini, suivi du poids et administration des comptes.

**Technologies :** Java 17, Jakarta Persistence (Hibernate), SQL Server, Gson, HTML et CSS, Maven, JUnit.

## Démarrer

1. Exécuter `sql/schema.sql` dans SQL Server.
2. Copier `config/application.properties.example` sous le nom `config/application.properties` et choisir `admin.password`.
3. Copier `.env.example` sous le nom `.env` et y mettre la clé Gemini.
4. Lancer `start.ps1`, puis ouvrir <http://localhost:8085>.

Après une modification du code : arrêter le site, lancer `build.ps1` (compilation et tests), puis `start.ps1`.

Les deux scripts utilisent Java 17 et Maven placés dans le dossier `.runtime`.

## Le code

| Package | Rôle |
| --- | --- |
| `Main` | Lit la configuration et démarre le serveur. |
| `web` | `WebHandler` reçoit toutes les requêtes, `Session` retient l'utilisateur connecté, `FileHandler` envoie le CSS et les icônes. |
| `page` | Une classe par écran : elle fabrique la page HTML. |
| `service` | Règles : comptes (`UserService`), plans (`PlanService`), suivi (`ProgressService`), contrôle des saisies (`Inputs`). |
| `ai` | Appel à Gemini (`GeminiClient`), contrôle des réponses (`AiValidation`), calories (`MealTargets`). |
| `dao` | Connexion à la base (`JpaUtil`) et recherche d'utilisateurs (`UserDao`). |
| `model` | 12 entités JPA : une classe = une table. |
| `util` | Hachage des mots de passe (`Passwords`). |

**Chemin d'une requête :** navigateur → `WebHandler` → un service → JPA → SQL Server, puis une classe de `page` fabrique le HTML renvoyé au navigateur.
