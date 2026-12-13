# HelpDesk — gestion de tickets de support (Spring Boot 4 + Thymeleaf)

Projet JEE : application web de gestion de tickets de support qui applique tout le cours
(Spring Boot, Thymeleaf, SOLID, Java 21, tests).

## Lancer
```bash
mvn spring-boot:run        # puis http://localhost:8080
mvn test                   # tests unitaires + intégration
```
Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:helpdesk`, user `sa`, mot de passe vide)
Actuator : http://localhost:8080/actuator/health

---

## Réponses à la grille « Project evaluation »

**1. Idée générale.** Application web permettant à des clients de signaler un problème (ticket), à des agents de
le prendre en charge et le résoudre, et à un administrateur de superviser l'activité. Chaque ticket suit un
workflow et possède un délai (SLA) selon sa priorité.

**2. Modules.**
1. Gestion des tickets (création, consultation, assignation, changement de statut, priorité)
2. Gestion des utilisateurs (clients, agents, admin)
3. Suivi & statistiques (tableau de bord, tickets en retard)
4. Notifications (email simulé, asynchrone)
5. Export (CSV)

**3. Fonctionnalités par module.**
| Module | Fonctionnalités |
|---|---|
| Tickets | créer, lister (filtre par client), détail, assigner à un agent, changer le statut, changer la priorité, historique |
| Utilisateurs | lister, créer (validation + email unique) |
| Suivi | compteurs par statut, tickets en retard (SLA dépassé) |
| Notifications | email au client (création, changement de statut), email à l'agent (assignation) |
| Export | téléchargement CSV de tous les tickets |

**4. Acteurs.** Client, Agent, Administrateur.

**5. Fonctionnalités par acteur.**
| Acteur | Fonctionnalités |
|---|---|
| Client | créer un ticket, consulter ses tickets, recevoir les notifications |
| Agent | consulter tous les tickets, se voir assigner un ticket, changer le statut, changer la priorité |
| Administrateur | gérer les utilisateurs, assigner les tickets, consulter le tableau de bord, exporter en CSV |

> Dans cette version, il n'y a pas de login : l'acteur est choisi dans les formulaires.
> Extension possible : Spring Security (rôles CLIENT / AGENT / ADMIN).

**6. Workflow du ticket.**
```
OPEN ──assignation──▶ IN_PROGRESS ──▶ RESOLVED ──▶ CLOSED
  │                     ▲  │            │
  └──────▶ CLOSED       └──┘◀───────────┘ (réouverture)
```
Transitions autorisées (classe `TicketStatus`) :
OPEN → IN_PROGRESS, CLOSED · IN_PROGRESS → OPEN, RESOLVED · RESOLVED → IN_PROGRESS, CLOSED · CLOSED → (fin).
Toute autre transition lève `InvalidTransitionException`.

**7. Dépôt Git.**
```bash
git init && git add . && git commit -m "Initial HelpDesk"
git remote add origin <url GitLab/GitHub> && git push -u origin main
```

---

## Où chaque notion du cours est appliquée

| Cours | Fichier(s) |
|---|---|
| Architecture MVC (Jakarta EE) | `domain` (Model) · `service` · `web` (Controller) · `templates` (View) |
| Spring Boot : starters, auto-config, embedded Tomcat, `application.yml`, Actuator | `pom.xml`, `application.yml` |
| Injection de dépendances / IoC (par constructeur) | tous les `@Service`, `@Controller` |
| Spring Data JPA | `repository/*`, entités `Ticket`, `AppUser`, `TicketHistory` |
| Bean Validation | `TicketForm`, `UserForm` |
| `@ControllerAdvice` | `web/GlobalExceptionHandler` |
| **SRP** | `TicketMapper` (conversion), `TicketExportService` (CSV), `SlaCalculator` (délais) séparés du service métier |
| **OCP** | `SlaPolicy` : une nouvelle priorité = un nouveau bean dans `SlaConfig`, rien d'autre à modifier |
| **LSP** | toutes les implémentations de `NotificationService` sont interchangeables |
| **ISP** | `TicketQueryService` (lecture) / `TicketCommandService` (écriture) |
| **DIP** | services dépendent d'interfaces ; `@Qualifier("virtual")`, `@Qualifier("email")` |
| Java 21 : **sealed** | `TicketEvent` (sealed interface) |
| Java 21 : **records** | `TicketSummary`, `TicketDetail`, `TicketStats`, `HistoryLine`, `FixedSlaPolicy`, événements |
| Java 21 : **record patterns** (switch, imbriqués) | `TicketEventDescriber` |
| Java 21 : **virtual threads** | `VirtualThreadNotificationService` + `spring.threads.virtual.enabled=true` |
| Thymeleaf : `${}` `*{}` `#{}` `@{}` `~{}` | tous les templates |
| Thymeleaf : `th:each` + `iterStat`, `th:if/unless`, `th:switch` | `tickets/list.html`, `users/list.html` |
| Thymeleaf : `th:object` / `th:field` / `th:errors` | `tickets/form.html`, `users/form.html` |
| Thymeleaf : fragments + layout | `layout.html` (`head`, `navbar(active)`, `flash`, `footer`) |
| i18n | `messages.properties` (FR), `messages_en.properties` (EN) |
| Tests : JUnit 5 | `TicketStatusTest`, `SlaCalculatorTest` |
| Tests : Mockito (`@Mock`, `@InjectMocks`, `@Captor`) + AssertJ | `TicketServiceImplTest` |
| Tests d'intégration | `TicketWebTest` (`@SpringBootTest` + MockMvc) |

## À ajouter si tu as le temps (bonus pour la prof)
- **Java 25** (si tu as le JDK 25) : *Flexible Constructor Bodies* ou *Scoped Values*, à mettre dans le README avec la version du JDK.
- **BDD** : scénario Cucumber « Étant donné un ticket OPEN, quand l'agent est assigné, alors le statut est IN_PROGRESS ».
- **SonarQube** / rapport de couverture JaCoCo.
- **Spring Security** pour de vrais logins par rôle.
- Remplacer H2 par MySQL/PostgreSQL (un profil `prod`).

## Dépannage
- `spring-boot-starter-web` introuvable avec Boot 4 : remplace-le par `spring-boot-starter-webmvc`
  (ou passe le parent à `3.5.x`, le code est identique).
- Les pages chargent Bootstrap depuis un CDN : une connexion internet est nécessaire pour le style.
