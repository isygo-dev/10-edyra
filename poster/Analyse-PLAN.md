# ISYGO PLAN & EDYRA Pilot

# Document directeur d'architecture, de transformation, d'optimisation et d'évolution

**Version :** 2.0  
**Date :** 30 novembre 2026  
**Statut :** Document de référence pour l'implémentation avec Claude Code  
**Périmètre :** ISYGO Plan Core, EDYRA et futures applications métier  
**Rôle attendu de Claude Code :** Principal Software Architect, Senior Backend Engineer, Performance Engineer et
Technical Lead

---

# 1. Objet du document

Ce document définit la vision technique et fonctionnelle, l'architecture cible, les principes de conception et le plan
de travail nécessaires pour faire évoluer ISYGO Plan et EDYRA vers une plateforme de planification générique,
performante, modulaire et réutilisable.

Il constitue le document directeur que Claude Code doit suivre pour analyser, concevoir, transformer, optimiser,
développer et valider la solution.

Il ne s'agit pas de créer une nouvelle plateforme à partir de zéro.

ISYGO Plan et EDYRA sont déjà développés. Ils disposent d'un existant fonctionnel et technique qui doit être étudié et
valorisé.

Cependant, les deux produits ne sont pas encore en production. Il n'existe donc pas d'obligation de conserver
artificiellement leur implémentation actuelle.

**La priorité est la qualité finale du produit, pas la conservation du code historique.**

Claude Code peut modifier profondément l'architecture, refactoriser, remplacer ou réécrire des composants, faire évoluer
les modèles de données, revoir les APIs, changer les mécanismes internes ou réorganiser les modules lorsque ces
changements apportent une amélioration réelle et justifiée.

---

# 2. Contexte et état initial

## 2.1. ISYGO Plan

- D:\work\isygo\02-wams-core\08-plan-core
- D:\work\isygo\02-wams-core\10-starter-test\80-plan-management
- Front ui : D:\work\isygo\02-wams-core\08-plan-core\04-plan-starter-ui

ISYGO Plan est un moteur générique de planification et d'optimisation.

Il doit fournir un ensemble de capacités communes permettant de résoudre différents problèmes de planification sans
réimplémenter les mécanismes fondamentaux dans chaque application.

Les domaines fonctionnels envisagés comprennent notamment :

- La planification scolaire.
- La planification des ressources humaines.
- La planification des équipes et des rotations.
- L'affectation des interventions et la gestion des déplacements.
- La planification industrielle.
- L'ordonnancement des opérations.
- La gestion de ressources limitées et de calendriers.
- D'autres problèmes d'optimisation combinatoire.

L'existant comprend notamment des travaux autour de :

- OR-Tools CP-SAT.
- OR-Tools Routing.
- Timefold.
- La gestion des jobs de planification.
- La gestion des contraintes et des objectifs.
- L'exécution asynchrone.
- Kafka.
- PostgreSQL.
- Le multi-tenancy.
- Les mécanismes de cache.
- La configuration et le monitoring.

Cette liste est un point de départ. Claude Code doit vérifier précisément ce qui existe, ce qui fonctionne et ce qui est
réellement utilisé.

## 2.2. EDYRA Pilot

- D:\work\isygo\10-edyra\03-edyra-pilot
- D:\work\isygo\10-edyra\10-starter-test\03-edyra-pilot
- Front ui: D:\work\isygo\10-edyra\10-starter-test\03-edyra-pilot\02-pilot-ui

EDYRA est une application métier destinée aux établissements scolaires.

Elle doit exploiter les capacités de planification d'ISYGO Plan pour répondre aux besoins des établissements éducatifs.

L'application dispose déjà de fonctionnalités de calcul et de planification d'emploi de temps.

Claude Code doit analyser l'existant avant de déterminer les évolutions nécessaires.

Le périmètre scolaire peut notamment couvrir :

## 2.3. Situation du projet

Les produits ne sont pas encore en production.

Cette situation permet de :

- Revoir les décisions architecturales.
- Corriger les problèmes structurels.
- Supprimer les abstractions inutiles.
- Remplacer les composants inadaptés.
- Faire évoluer les contrats.
- Réorganiser les modules.
- Reconcevoir les modèles de données.
- Revoir les stratégies de persistance.
- Optimiser les algorithmes.
- Réécrire certaines parties si nécessaire.

Il faut néanmoins conserver les connaissances métier et les fonctionnalités qui apportent de la valeur.

---

# 3. Vision produit cible

## 3.1. Vision générale

Construire une plateforme composée :

1. D'un Core générique ISYGO Plan.
2. D'adaptateurs de moteurs d'optimisation.
3. D'applications métier indépendantes.
4. D'une infrastructure commune d'exécution, de persistance et d'observabilité.

Le Core doit fournir les capacités communes de planification.

Les applications métier doivent porter leurs propres règles fonctionnelles, leurs données et leur expérience
utilisateur.

## 3.2. Architecture logique cible

```text
                     APPLICATIONS METIER
       +----------------+----------------+----------------+
       |     EDYRA      |   WORKFORCE    | DISPATCH/FIELD |
       |   Education    | HR Scheduling  | Field Planning |
       +----------------+----------------+----------------+
                              |
                              v
                     ISYGO PLAN API
                              |
                              v
                    ISYGO PLAN CORE
       +----------------------------------------------+
       | Job & Execution Management                   |
       | Planning Model & Scenario Management         |
       | Constraint Management                        |
       | Objective Management                          |
       | Validation & Result Management               |
       | Scheduling Lifecycle                         |
       | Multi-Tenant Context                          |
       +----------------------------------------------+
                              |
                              v
                    SOLVER ABSTRACTION
       +----------------+----------------+-------------+
       |    CP-SAT      |    ROUTING      |   TIMEFOLD  |
       | Combinatorial  | Vehicle Routing| Scheduling  |
       +----------------+----------------+-------------+
                              |
                              v
                   INFRASTRUCTURE LAYER
       +----------------------------------------------+
       | PostgreSQL | Kafka | Redis | Cache           |
       | Monitoring | Logging | Metrics | Tracing     |
       +----------------------------------------------+
```

Cette représentation est logique. Elle ne signifie pas que chaque bloc doit nécessairement devenir un microservice
indépendant.

Le choix entre modules internes et services distribués doit être déterminé par les besoins réels de déploiement, de
performance, de résilience et de maintenance.

## 3.3. Responsabilités du Core

ISYGO Plan doit être responsable des mécanismes génériques :

- Réception et validation des demandes de planification.
- Gestion du cycle de vie des jobs.
- Gestion des scénarios.
- Modélisation générique des ressources et des activités.
- Gestion des contraintes.
- Gestion des objectifs.
- Préparation des modèles d'optimisation.
- Sélection du moteur.
- Exécution des moteurs.
- Gestion des résultats.
- Gestion des erreurs.
- Historisation et traçabilité.
- Exécution asynchrone.
- Multi-tenancy.
- Observabilité.

Le Core ne doit pas contenir de règles spécifiques à EDYRA, Workforce ou APS.

## 3.4. Responsabilités des applications métier

Chaque application doit rester responsable de :

- Ses entités métier.
- Ses règles fonctionnelles.
- Ses validations spécifiques.
- La traduction des besoins métier vers le modèle de planification.
- La présentation des résultats.
- Les workflows métier.
- La gestion des utilisateurs et des autorisations applicatives.
- La validation métier finale.

EDYRA, par exemple, doit traduire les données scolaires en problème de planification exploitable par ISYGO Plan.

Le Core ne doit pas connaître les notions de classe scolaire, d'enseignant ou de matière comme des règles métier
intrinsèques.

---

# 4. Principes architecturaux obligatoires

## 4.1. Séparation des responsabilités

Chaque composant doit avoir une responsabilité clairement définie.

Éviter :

- Les services monolithiques contenant plusieurs responsabilités.
- Les dépendances circulaires.
- Les règles métier dispersées dans les contrôleurs.
- Les règles EDYRA dans le Core.
- Les accès directs aux repositories depuis les couches qui ne devraient pas les connaître.
- Les dépendances directes aux classes internes des moteurs d'optimisation dans les applications métier.

Favoriser :

- Une architecture modulaire.
- Des interfaces explicites.
- Des dépendances orientées vers les abstractions pertinentes.
- Des composants testables.
- Une séparation entre orchestration, domaine, infrastructure et intégration.

Ne pas introduire systématiquement une architecture complexe en couches si elle n'apporte aucune valeur.

## 4.2. Réutilisabilité

Toute fonctionnalité potentiellement commune doit être étudiée pour éviter sa duplication.

Exemples :

- Gestion des jobs.
- Gestion des scénarios.
- Gestion des contraintes.
- Gestion des objectifs.
- Gestion des calendriers.
- Validation des modèles.
- Exécution des moteurs.
- Gestion des résultats.
- Comparaison de solutions.
- Gestion des erreurs.
- Gestion des événements.
- Gestion de l'idempotence.

Une fonctionnalité ne doit être mutualisée que si son comportement est réellement commun.

Ne pas créer des abstractions génériques artificielles qui rendent le code plus complexe.

## 4.3. Performance

La performance est un objectif architectural majeur.

Elle doit être mesurée à chaque étape.

Les optimisations doivent concerner :

- Le traitement des données avant résolution.
- La construction des modèles.
- Le nombre de variables.
- Le nombre de contraintes.
- Le nombre d'intervalles.
- La taille des expressions d'objectifs.
- Le prétraitement.
- Le presolve.
- La recherche de solutions.
- La mémoire.
- La concurrence.
- La sérialisation.
- Les communications réseau.
- La persistance des résultats.

Ne pas optimiser uniquement le temps de résolution. Le temps total de traitement doit être mesuré.

## 4.4. Évolutivité

L'ajout d'une application ou d'un moteur ne doit pas nécessiter une modification importante de l'ensemble du Core.

Il doit être possible d'ajouter :

- Un nouveau domaine métier.
- Un nouveau type de contrainte.
- Un nouvel objectif.
- Un nouvel adaptateur de moteur.
- Une nouvelle stratégie de résolution.
- Un nouveau type de ressource.

Les extensions doivent respecter les contrats existants ou faire évoluer ceux-ci de manière maîtrisée.

## 4.5. Simplicité

Ne pas multiplier les technologies, services, abstractions et couches sans bénéfice démontré.

Privilégier une solution :

- Compréhensible.
- Performante.
- Testable.
- Maintenable.
- Observable.
- Facile à déployer.

---

# 5. Liberté de transformation du code existant

Cette section est fondamentale.

## 5.1. Ce qui peut être modifié

Claude Code est autorisé à :

- Refactoriser les classes.
- Modifier les signatures internes.
- Revoir les interfaces.
- Remplacer les implémentations.
- Remplacer les algorithmes.
- Revoir les modèles de données.
- Modifier les entités et les relations.
- Revoir les repositories.
- Modifier les APIs.
- Faire évoluer les contrats Kafka.
- Revoir les mécanismes de cache.
- Modifier les stratégies de persistance.
- Reconcevoir les mécanismes d'exécution asynchrone.
- Fusionner ou séparer des composants.
- Supprimer du code obsolète.
- Réécrire un composant complet si nécessaire.

## 5.2. Ce qui doit être protégé

La liberté technique ne signifie pas l'absence de contrôle.

Les éléments suivants doivent être identifiés et préservés ou remplacés par une solution fonctionnellement équivalente :

- Les fonctionnalités métier validées.
- Les règles métier importantes.
- Les données utiles.
- Les relations métier.
- Les contrôles de sécurité.
- L'isolation des tenants.
- Les scénarios existants.
- Les capacités de planification réellement utiles.
- Les contrats nécessaires aux applications.

Les APIs et les schémas de données peuvent évoluer. Leur migration doit simplement être cohérente et testée.

## 5.3. Justification des changements

Chaque transformation importante doit être justifiée par au moins un objectif concret :

- Amélioration mesurable de performance.
- Simplification de l'architecture.
- Suppression d'un couplage.
- Amélioration de la réutilisabilité.
- Correction d'un défaut.
- Amélioration de la sécurité.
- Meilleure testabilité.
- Réduction de la complexité.
- Meilleure capacité d'évolution.
- Amélioration de la fiabilité.

Ne pas remplacer un composant uniquement pour utiliser une technologie plus récente.

## 5.4. Stratégie de migration

Comme le système n'est pas en production, une migration progressive destinée à préserver la compatibilité avec une
production existante n'est pas systématiquement nécessaire.

Cependant, Claude Code doit :

- Identifier les données existantes à conserver.
- Prévoir les migrations de schéma.
- Prévoir les transformations de données.
- Mettre à jour les contrats concernés.
- Mettre à jour les tests.
- Mettre à jour les configurations.
- Mettre à jour la documentation.
- Vérifier qu'aucune fonctionnalité utile ne disparaît involontairement.

Les migrations destructrices doivent être documentées et validées avant exécution.

---

# 6. Architecture technique à étudier

Claude Code doit analyser l'architecture réelle avant de retenir les décisions définitives.

## 6.1. Architecture applicative

Étudier :

- La structure Maven.
- Les modules.
- Les packages.
- Les dépendances.
- Les responsabilités des services.
- Les interfaces.
- Les DTO.
- Les entités.
- Les repositories.
- Les contrôleurs.
- Les mécanismes de validation.
- La gestion des erreurs.

Objectif : obtenir une architecture cohérente, modulaire et adaptée à la complexité réelle.

## 6.2. Architecture du moteur de planification

Étudier la séparation entre :

- Le modèle métier.
- Le modèle mathématique.
- Les contraintes.
- Les objectifs.
- Les stratégies de résolution.
- Les adaptateurs de moteurs.
- Les résultats.
- La validation des solutions.

Il faut éviter que les applications métier dépendent directement des structures internes de CP-SAT ou Timefold.

## 6.3. Architecture des moteurs

### CP-SAT

Conserver CP-SAT comme moteur de référence pour les problèmes de programmation par contraintes et d'optimisation
combinatoire adaptés à ce moteur.

Étudier :

- La construction des variables.
- Les variables booléennes.
- Les variables entières.
- Les intervalles.
- Les intervalles optionnels.
- Les contraintes de précédence.
- Les contraintes de capacité.
- Les contraintes d'exclusion.
- Les contraintes de calendrier.
- Les expressions d'objectifs.
- Les paramètres du solveur.
- Les stratégies de recherche.

### OR-Tools Routing

Étudier son utilisation pour les problèmes de routage :

- Déplacements.
- Affectation de véhicules.
- Tournées.
- Dépôts.
- Fenêtres temporelles.
- Capacités.
- Distances.
- Temps de déplacement.

Ne pas utiliser CP-SAT pour tous les problèmes par défaut si un moteur spécialisé est plus adapté.

### Timefold

Évaluer son intérêt pour les problèmes de planification et d'affectation.

Comparer :

- Temps de résolution.
- Qualité des solutions.
- Facilité d'expression des contraintes.
- Consommation mémoire.
- Maintenabilité.
- Facilité d'intégration.
- Comportement sur les jeux de données réels.

Ne pas conserver ou remplacer Timefold par principe. La décision doit être fondée sur des benchmarks.

## 6.4. Gestion des jobs

Étudier le cycle de vie complet :

```text
CREATED
   |
   v
VALIDATING
   |
   v
QUEUED
   |
   v
RUNNING
   |
   +------> COMPLETED
   |
   +------> FAILED
   |
   +------> CANCELLED
   |
   +------> TIMEOUT
```

Les états définitifs doivent être adaptés à l'implémentation réelle.

Étudier :

- La création.
- La validation.
- La mise en file.
- L'exécution.
- Le suivi.
- L'annulation.
- Les timeouts.
- Les erreurs.
- Les retries.
- La persistance.
- La récupération après redémarrage.
- La gestion des doublons.
- La concurrence.

Une requête de planification longue ne doit pas bloquer inutilement un thread HTTP.

## 6.5. Kafka et communication asynchrone

Vérifier :

- Les topics.
- Les producteurs.
- Les consommateurs.
- Les clés de partitionnement.
- Les groupes de consommateurs.
- Les retries.
- Les dead-letter queues.
- Les événements en double.
- Les événements perdus.
- Les erreurs de traitement.
- La cohérence entre persistance et publication.

L'idempotence doit être garantie pour les opérations critiques.

Un identifiant de job et un identifiant d'événement peuvent participer à la détection des doublons, selon les contrats
retenus.

Étudier Inbox/Outbox si les mécanismes existants ne garantissent pas une publication fiable.

Ne pas introduire ces patterns sans besoin démontré.

## 6.6. Persistance

PostgreSQL doit être évalué comme source de vérité pour les données métier, les jobs, les scénarios et les résultats
persistants.

Étudier :

- Les index.
- Les requêtes.
- Les plans d'exécution.
- Les transactions.
- Les relations.
- Les stratégies de pagination.
- Les écritures volumineuses.
- Les verrous.
- Les accès concurrents.
- Les performances des repositories.

Redis peut être utilisé pour le cache, la coordination ou d'autres besoins identifiés.

Le cache ne doit pas devenir une source de vérité.

## 6.7. Multi-tenancy

Le multi-tenancy est une exigence structurante.

Étudier les mécanismes existants :

- DATABASE.
- SCHEMA.
- DISCRIMINATOR.
- GDM, si cette stratégie existe réellement dans le projet.

Vérifier :

- La résolution du tenant.
- Le contexte d'exécution.
- Les requêtes SQL.
- Les transactions.
- Les événements Kafka.
- Les caches.
- Les jobs.
- Les résultats.
- Les traitements asynchrones.
- Les permissions.

Aucune opération ne doit pouvoir accéder aux données d'un autre tenant sans autorisation explicite.

## 6.8. Observabilité

Définir les métriques utiles :

- Nombre de jobs.
- Jobs en attente.
- Jobs en cours.
- Jobs terminés.
- Jobs en échec.
- Durée totale.
- Durée de prétraitement.
- Durée de construction du modèle.
- Durée de presolve.
- Durée de résolution.
- Durée de persistance.
- Nombre de variables.
- Nombre de contraintes.
- Nombre d'intervalles.
- Taille des objectifs.
- Mémoire consommée.
- Nombre de retries.
- Taux d'erreur.
- Utilisation des workers.

Chaque job doit pouvoir être suivi à travers ses différentes étapes.

---

# 7. Feuille de route générale

Le projet est organisé en phases.

Les phases P0 à P5 concernent principalement le Core et son intégration avec EDYRA.

Les phases P6 à P9 concernent l'extension de la plateforme à de nouveaux domaines.

Les phases doivent être exécutées dans l'ordre logique, mais certaines tâches peuvent être parallélisées après
identification des dépendances.

---

# 8. P0 — Audit technique et fonctionnel complet

**Objectif : connaître précisément l'existant avant toute transformation.**

Cette phase commence immédiatement.

## 8.1. Périmètre

Auditer :

- Le dépôt ISYGO Plan.
- Le dépôt EDYRA.
- Leurs dépendances.
- Leur intégration.
- Leur configuration.
- Leurs tests.
- Leur déploiement.
- Leurs performances.

Identifier les répertoires et modules réels. Ne pas supposer leur emplacement.

## 8.2. Audit ISYGO Plan

Étudier :

1. Structure des modules.
2. Packages et responsabilités.
3. APIs REST.
4. DTO.
5. Entités.
6. Repositories.
7. Services.
8. Modèles de planification.
9. Contraintes.
10. Objectifs.
11. Moteurs.
12. Adaptateurs.
13. Construction des modèles.
14. Gestion des jobs.
15. Gestion des scénarios.
16. Kafka.
17. Persistance.
18. Cache.
19. Multi-tenancy.
20. Gestion des erreurs (le plus explicite possible).
21. Monitoring.
22. Configuration.
23. Docker.
24. Tests.
25. Performance.

Pour chaque composant, déterminer :

- Son rôle.
- Ses dépendances.
- Son utilisation réelle.
- Son niveau de réutilisabilité.
- Ses limitations.
- Ses problèmes éventuels.
- Son potentiel d'amélioration.

## 8.3. Audit EDYRA Pilot

Étudier :

- Structure de l'application.
- Modèle de données scolaire.
- Gestion des établissements.
- Gestion des années scolaires.
- Gestion des classes.
- Gestion des enseignants.
- Gestion des matières.
- Gestion des salles.
- Disponibilités.
- Calendriers.
- Contraintes.
- Génération des emplois du temps.
- Gestion des scénarios.
- Publication.
- Interfaces utilisateur.
- Services.
- Dialogues.
- APIs.
- Intégration avec ISYGO Plan.
- Les erreurs issues de la planification (le plus explicite possible pour aider l'utilisateur à comprendre les problèmes
  et les corriger).

Identifier les fonctionnalités existantes, les fonctionnalités incomplètes et les besoins manquants.

## 8.4. Audit de l'intégration EDYRA Pilot / ISYGO Plan

Suivre un scénario complet :

1. L'utilisateur demande une génération d'emploi du temps.
2. EDYRA Pilot récupère les données nécessaires.
3. EDYRA Pilot construit la demande de planification.
4. La demande est transmise à ISYGO Plan.
5. Le Core valide les données.
6. Le job est créé.
7. Le traitement est exécuté.
8. Le moteur produit une solution.
9. Le résultat est enregistré.
10. EDYRA Pilot récupère le résultat.
11. EDYRA Pilot le transforme en objets métier.
12. L'utilisateur consulte, valide et publie le résultat.

Identifier chaque transformation et chaque point de défaillance possible.

## 8.5. Audit des performances

Utiliser les logs et les jeux de données existants.

Un historique de résolution a notamment montré des modèles de l'ordre de :

- 39 004 variables.
- 71 431 contraintes.
- 20 419 intervalles.
- 19 903 intervalles optionnels.
- 38 488 variables booléennes.
- Plus de 1,2 million de termes dans l'objectif.
- Environ 281 secondes de presolve sur un cas observé.

Ces valeurs sont des observations historiques, pas des objectifs universels ni des limites du moteur.

Claude Code doit retrouver les traces disponibles, vérifier les chiffres et construire une baseline reproductible.

Mesurer :

- Temps de préparation.
- Temps de construction.
- Temps de presolve.
- Temps de résolution.
- Temps total.
- Mémoire.
- Nombre de variables.
- Nombre de contraintes.
- Qualité de la solution.
- Taux de succès.

## 8.6. Critères d'acceptation

P0 est terminé lorsque :

- Les deux applications ont été analysées.
- Les fonctionnalités existantes sont inventoriées.
- L'architecture réelle est documentée.
- Les dépendances sont identifiées.
- Les problèmes sont classés par priorité.
- Les performances de référence sont mesurées autant que possible.
- Les risques sont identifiés.
- Une architecture cible est proposée.
- Un plan de transformation détaillé est disponible.

**P0 est une phase d'analyse. Aucune modification fonctionnelle ou structurelle du code ne doit être effectuée pendant
cette phase.**

---

# 9. P1 — Architecture cible et transformation du Core

**Objectif : construire un Core générique et robuste à partir de l'existant.**

## 9.1. Scénario

Une nouvelle application métier doit pouvoir utiliser ISYGO Plan sans implémenter ses propres mécanismes de gestion des
jobs, d'exécution, de scénarios et de résolution.

## 9.2. Travaux à réaliser

Après validation de l'architecture cible :

- Réorganiser les modules si nécessaire.
- Clarifier les responsabilités.
- Éliminer les dépendances inutiles.
- Découpler le domaine métier des moteurs.
- Définir les contrats internes.
- Améliorer la validation des demandes.
- Standardiser les résultats.
- Rationaliser la gestion des scénarios.
- Améliorer la gestion des erreurs.
- Améliorer les interfaces entre Core et applications.
- Éliminer les duplications.
- Améliorer la testabilité.

## 9.3. Architecture logique souhaitée

Le Core peut être organisé autour des responsabilités suivantes :

```text
plan-core
  planning
  scenario
  constraint
  objective
  resource
  activity
  job
  execution
  result
  validation

plan-engine
  engine-api
  cpsat-adapter
  routing-adapter
  timefold-adapter

plan-infrastructure
  persistence
  messaging
  cache
  observability
  tenancy

plan-api
  rest
  dto
  validation
```

Cette structure est indicative. Claude Code doit l'adapter à la structure existante et ne pas créer des modules
artificiels.

## 9.4. Critères d'acceptation

- Le Core ne contient pas de règles métier EDYRA.
- Les applications utilisent des contrats compréhensibles.
- Les moteurs sont découplés du domaine.
- Les mécanismes communs sont réutilisables.
- Les tests unitaires et d'intégration sont satisfaisants.
- L'architecture est documentée.
- Les dépendances sont maîtrisées.

---

# 10. P2 — Optimisation approfondie de CP-SAT

**Objectif : améliorer significativement les performances sans dégrader la qualité métier des solutions.**

Cette phase est prioritaire compte tenu de la complexité des modèles déjà observés.

## 10.1. Analyse préalable

Pour chaque problème représentatif, identifier :

- Le nombre de ressources.
- Le nombre d'activités.
- Le nombre de périodes.
- Les variables.
- Les variables booléennes.
- Les intervalles.
- Les intervalles optionnels.
- Les contraintes.
- Les expressions d'objectifs.
- Les contraintes redondantes.
- Les symétries.
- Les domaines de variables.
- Les temps de construction.
- Les temps de presolve.
- Les temps de résolution.

## 10.2. Optimisation du prétraitement

Étudier :

- La réduction des candidats.
- La suppression des affectations impossibles.
- La préparation des domaines.
- Le regroupement des données.
- La prévalidation des contraintes.
- La réduction des calculs répétés.
- La mise en cache des calculs réellement réutilisables.

Les données inutiles ne doivent pas être transmises au modèle.

## 10.3. Optimisation de la construction

Étudier :

- La création des variables.
- Les intervalles.
- Les intervalles optionnels.
- Les expressions linéaires.
- Les contraintes répétitives.
- Les contraintes redondantes.
- Les boucles de construction.
- Les allocations mémoire.
- Les structures de données intermédiaires.

Éviter de reconstruire inutilement des expressions et des objets.

## 10.4. Optimisation des contraintes

Étudier chaque famille de contraintes.

Pour chacune :

- Vérifier sa nécessité.
- Vérifier son exactitude.
- Vérifier si elle est redondante.
- Vérifier son coût.
- Étudier une formulation alternative.
- Comparer le nombre de variables et de contraintes.
- Comparer les performances.

Ne jamais supprimer une contrainte métier simplement parce qu'elle coûte cher.

## 10.5. Optimisation des objectifs

L'objectif peut devenir particulièrement coûteux lorsque des milliers de variables et de pénalités sont agrégées.

Étudier :

- Le nombre de termes.
- Les expressions répétées.
- Les pondérations.
- Les niveaux de priorité.
- Les objectifs lexicographiques.
- Les pénalités dominantes.
- Les formulations alternatives.
- La normalisation des poids.

Vérifier que les optimisations ne modifient pas involontairement les priorités métier.

## 10.6. Paramétrage du solveur

Évaluer :

- Nombre de workers.
- Time limit.
- Presolve.
- Search branching.
- Random seed.
- Log search progress.
- Gestion des solutions intermédiaires.
- Paramètres adaptés à la taille du problème.

Les paramètres doivent être configurables et documentés.

Ne pas utiliser un nombre de workers maximal sans mesurer son effet sur les ressources disponibles.

## 10.7. Benchmarks

Créer un jeu de benchmarks représentatif :

- Petit établissement.
- Établissement moyen.
- Grand établissement.
- Cas fortement contraint.
- Cas avec disponibilités complexes.
- Cas avec objectifs multiples.

Comparer systématiquement :

- Temps total.
- Temps de construction.
- Presolve.
- Résolution.
- Mémoire.
- Qualité de solution.
- Taux de succès.

## 10.8. Critères d'acceptation

- Les règles métier restent correctes.
- Les solutions restent valides.
- Les performances sont comparées à une baseline.
- Les améliorations sont mesurables.
- Les régressions sont expliquées.
- Les configurations sont documentées.
- Les tests couvrent les cas limites.

---

# 11. P3 — Fiabilisation de l'exécution asynchrone

**Objectif : rendre les traitements de planification fiables, observables et maîtrisés.**

## 11.1. Scénarios

### Scénario A : traitement normal

- Une application soumet un job.
- Le Core valide et enregistre le job.
- Le traitement est placé dans une file.
- Un worker exécute le job.
- Le résultat est persisté.
- Le statut est mis à jour.
- L'application récupère le résultat.

### Scénario B : redémarrage d'un worker

- Un worker s'arrête pendant un traitement.
- Le système identifie le job incomplet.
- Le job est récupéré ou marqué en erreur.
- Le traitement ne provoque pas de doublons métier.

### Scénario C : message Kafka dupliqué

- Un événement déjà traité est reçu.
- Le système identifie le doublon.
- Le traitement n'est pas exécuté une seconde fois de manière non contrôlée.

### Scénario D : annulation

- Une application demande l'annulation.
- Le Core vérifie l'état du job.
- Le traitement est interrompu si possible.
- Le statut final est cohérent.

## 11.2. Travaux

- Revoir les transitions d'état.
- Vérifier les transactions.
- Améliorer l'idempotence.
- Revoir les retries.
- Gérer les timeouts.
- Gérer les erreurs définitives.
- Contrôler la concurrence.
- Isoler les workers.
- Garantir la persistance des résultats.
- Vérifier la récupération après redémarrage.

## 11.3. Critères d'acceptation

- Aucun job ne disparaît silencieusement.
- Les doublons sont maîtrisés.
- Les erreurs sont traçables.
- Les jobs peuvent être suivis.
- Les workers ne sont pas bloqués par des traitements HTTP longs.
- Les résultats persistés sont cohérents.
- Les traitements concurrents sont contrôlés.

---

# 12. P4 — Optimisation et évolution de l'intégration EDYRA

**Objectif : exploiter correctement le Core sans reconstruire EDYRA inutilement.**

## 12.1. Scénario principal

Un établissement souhaite générer ou améliorer son emploi du temps.

EDYRA :

1. Récupère les données scolaires.
2. Vérifie leur cohérence.
3. Identifie les disponibilités.
4. Construit le modèle de planification.
5. Soumet la demande à ISYGO Plan.
6. Suit le job.
7. Récupère la solution.
8. Vérifie la validité métier.
9. Présente les résultats.
10. Permet la validation et la publication.

## 12.2. Travaux possibles

- Revoir les DTO.
- Optimiser la construction des demandes.
- Réduire les appels réseau.
- Améliorer la validation des données.
- Améliorer les messages d'erreur.
- Optimiser la récupération des résultats.
- Améliorer le suivi des jobs.
- Améliorer la gestion des scénarios.
- Revoir la persistance des solutions.
- Améliorer la comparaison des scénarios.
- Améliorer les temps de chargement.
- Réduire les transformations redondantes.

## 12.3. Fonctionnalités complémentaires à étudier

Ces fonctionnalités sont des propositions à évaluer, pas des engagements d'implémentation automatique :

- Comparaison de plusieurs emplois du temps.
- Explication des cours non planifiés.
- Visualisation des conflits.
- Réoptimisation locale.
- Verrouillage de certains cours.
- Préservation des affectations validées.
- Historique des publications.
- Comparaison avant/après.
- Gestion de variantes.
- Analyse de la qualité de l'emploi du temps.

## 12.4. Critères d'acceptation

- EDYRA exploite correctement ISYGO Plan.
- Les données scolaires restent cohérentes.
- Les contraintes métier sont validées.
- Les résultats sont exploitables.
- Les scénarios sont correctement isolés.
- Les performances sont mesurées.
- La publication est maîtrisée.
- Les règles métier scolaires restent dans EDYRA.

---

# 13. P5 — Évolution des moteurs d'optimisation

**Objectif : disposer de plusieurs moteurs adaptés aux différentes familles de problèmes.**

## 13.1. CP-SAT

À privilégier pour les problèmes combinatoires et de programmation par contraintes adaptés à sa modélisation.

## 13.2. Routing

À étudier pour les problèmes de tournées et de déplacements.

## 13.3. Timefold

À évaluer pour les problèmes de planification et d'affectation.

## 13.4. Sélection du moteur

Le choix du moteur peut être basé sur :

- Le type de problème.
- La taille du modèle.
- Le nombre de ressources.
- Le type de contraintes.
- Le temps de calcul.
- La qualité de la solution.
- Les besoins de réoptimisation.
- La consommation mémoire.

Ne pas imposer un moteur unique à tous les domaines.

## 13.5. Critères d'acceptation

- Les moteurs sont sélectionnés de façon explicite.
- Les applications ne dépendent pas de leurs implémentations internes.
- Les résultats sont normalisés.
- Les benchmarks sont disponibles.
- Les moteurs existants restent fonctionnels tant que leur remplacement n'est pas justifié.

---

# 14. P6 — Nouvelle application Workforce

**Objectif : construire une application de planification des ressources humaines en réutilisant ISYGO Plan.**

Cette phase ne doit commencer qu'après stabilisation suffisante du Core.

## 14.1. Périmètre fonctionnel

Étudier notamment :

- Employés.
- Compétences.
- Qualifications.
- Disponibilités.
- Congés.
- Équipes.
- Sites.
- Postes.
- Horaires.
- Shifts.
- Besoins de couverture.
- Préférences.
- Affectations.

## 14.2. Contraintes dures

Exemples :

- Un employé ne peut pas être affecté à deux postes simultanément.
- Un employé doit posséder les qualifications requises.
- Les disponibilités obligatoires doivent être respectées.
- Les horaires légaux doivent être respectés.
- Les besoins minimaux de couverture doivent être satisfaits.

Les règles légales doivent être validées selon le pays et le secteur ciblés.

## 14.3. Objectifs souples

Exemples :

- Répartir équitablement les heures.
- Limiter les changements de planning.
- Respecter les préférences.
- Réduire les heures supplémentaires.
- Améliorer la continuité des équipes.

## 14.4. Critères d'acceptation

- Un premier secteur métier est clairement choisi.
- Les contraintes sont documentées.
- Les résultats sont validés par des utilisateurs métier.
- Les données sont isolées par tenant.
- Le Core est réutilisé sans duplication des mécanismes génériques.

---

# 15. P7 — Nouvelle application Dispatch / Field

**Objectif : planifier les interventions et les déplacements de ressources sur le terrain.**

## 15.1. Périmètre

- Techniciens.
- Compétences.
- Véhicules.
- Interventions.
- Sites.
- Dépôts.
- Zones.
- Fenêtres horaires.
- Durées.
- Priorités.
- Déplacements.
- Affectations.
- Tournées.

## 15.2. Scénarios

### Affectation

Affecter les interventions aux ressources adaptées.

### Routage

Déterminer les tournées et les ordres de visite.

### Réoptimisation

Recalculer une partie du planning lorsqu'une intervention change ou qu'une ressource devient indisponible.

## 15.3. Critères d'acceptation

- Les compétences sont respectées.
- Les fenêtres temporelles sont prises en compte.
- Les déplacements sont calculés de manière cohérente.
- Les interventions prioritaires sont traitées.
- Les affectations verrouillées sont respectées lorsque nécessaire.
- La réoptimisation ne modifie pas inutilement les décisions validées.

---

# 16. P8 — Nouvelle application APS

**Objectif : construire une application d'ordonnancement industriel.**

## 16.1. Périmètre

- Sites industriels.
- Machines.
- Lignes.
- Ressources.
- Opérations.
- Ordres de fabrication.
- Gammes.
- Calendriers.
- Capacités.
- Précédences.
- Temps de préparation.
- Disponibilités.
- Matières nécessaires.

## 16.2. Scénarios

- Ordonnancement de commandes.
- Affectation des opérations.
- Gestion des capacités.
- Réduction des retards.
- Réduction des changements de série.
- Replanification après indisponibilité d'une machine.

## 16.3. Limites du périmètre

Ne pas construire un ERP complet.

Ne pas reconstruire un MRP complet.

L'application doit rester centrée sur la planification et l'ordonnancement.

Un pilote peut commencer avec des imports CSV ou Excel avant de mettre en place des intégrations plus complexes.

## 16.4. Critères d'acceptation

- Les contraintes industrielles sont modélisées.
- Les résultats sont cohérents avec les capacités.
- Les précédences sont respectées.
- Les performances sont mesurées sur des cas représentatifs.
- Les résultats sont exploitables par les responsables de production.

---

# 17. P9 — Extensions Maintenance et Supply

Ces domaines constituent des évolutions futures.

Ils pourront exploiter le Core pour :

- La planification de maintenance.
- L'affectation des équipes.
- La planification des interventions préventives.
- La disponibilité des équipements.
- La planification des approvisionnements.
- La gestion des capacités.
- La coordination entre ressources et opérations.

Ne pas transformer ISYGO Plan en CMMS, ERP ou MRP.

Le Core doit rester centré sur les capacités de planification et d'optimisation.

---

# 18. Modèle générique de planification

Claude Code doit vérifier si le modèle actuel couvre correctement les concepts communs.

Les concepts suivants constituent une référence d'analyse.

## 18.1. Planning

Représente une demande ou un problème de planification.

## 18.2. Resource

Représente une ressource pouvant participer à une activité.

## 18.3. Activity

Représente une activité à planifier.

## 18.4. Assignment

Représente l'affectation d'une activité à une ressource ou à un ensemble de ressources.

## 18.5. Constraint

Représente une règle à respecter.

Une contrainte peut être :

- Dure : obligatoire.
- Souple : pénalisée si elle n'est pas respectée.

## 18.6. Objective

Représente un objectif d'optimisation.

Exemples :

- Minimiser les coûts.
- Minimiser les retards.
- Réduire les conflits.
- Équilibrer les charges.
- Réduire les déplacements.

## 18.7. Scenario

Représente une variante de planification.

Il doit être possible de comparer plusieurs scénarios.

## 18.8. Solution

Représente le résultat produit par le moteur.

Elle doit contenir les informations nécessaires à la validation métier.

Ce modèle est conceptuel. Ne pas créer systématiquement une entité ou une table pour chaque concept si le modèle
existant est plus adapté.

---

# 19. Contrats et APIs

Claude Code doit inventorier les APIs existantes avant de les modifier.

Les contrats doivent être :

- Cohérents.
- Documentés.
- Validés.
- Versionnés lorsque nécessaire.
- Indépendants des classes internes des moteurs.

Étudier les capacités suivantes :

- Soumettre un planning.
- Valider une demande.
- Consulter un job.
- Annuler un job.
- Consulter une solution.
- Comparer des scénarios.
- Consulter les erreurs.
- Consulter les métriques d'exécution.

Exemple conceptuel de cycle :

```text
POST /api/plannings
        |
        v
POST /api/plannings/{id}/solve
        |
        v
GET /api/jobs/{jobId}
        |
        v
GET /api/jobs/{jobId}/result
```

Ces chemins ne sont pas des exigences de remplacement des APIs existantes. Claude Code doit d'abord examiner les
contrats actuels et proposer une convention cohérente.

---

# 20. Sécurité et isolation

Les exigences suivantes sont obligatoires :

- Isolation des tenants.
- Validation des entrées.
- Contrôle des permissions.
- Protection des APIs.
- Gestion sécurisée des événements.
- Protection contre les accès croisés.
- Gestion des secrets.
- Absence de données sensibles dans les logs.
- Traçabilité des opérations importantes.

Chaque traitement asynchrone doit transporter un contexte tenant fiable.

Les contrôles de sécurité doivent être appliqués dans les traitements synchrones et asynchrones.

---

# 21. Tests et validation

Aucune transformation importante ne doit être considérée comme terminée sans validation.

## 21.1. Tests unitaires

Tester :

- Les services.
- Les validations.
- Les contraintes.
- Les objectifs.
- Les adaptateurs.
- Les transformations.
- Les calculs.

## 21.2. Tests d'intégration

Tester :

- PostgreSQL.
- Kafka.
- Redis si utilisé.
- APIs.
- Transactions.
- Jobs.
- Workers.
- Persistance des résultats.
- Multi-tenancy.

Utiliser Testcontainers lorsque cela est adapté à l'environnement existant.

## 21.3. Tests de non-régression

Les fonctionnalités existantes doivent être couvertes.

Les tests doivent être corrigés ou remplacés lorsqu'ils ne reflètent plus les comportements attendus.

Ne jamais supprimer un test uniquement parce qu'il échoue après une modification.

## 21.4. Tests de performance

Créer des benchmarks reproductibles.

Chaque optimisation significative doit être comparée à une référence.

## 21.5. Tests métier EDYRA

Vérifier :

- Les disponibilités.
- Les affectations.
- Les conflits.
- Les contraintes pédagogiques.
- La cohérence des résultats.
- La validation.
- La publication.

Un résultat techniquement valide pour le solveur n'est pas nécessairement un emploi du temps valide pour l'
établissement.

EDYRA doit conserver sa validation métier.

---

# 22. Configuration et déploiement

Étudier la configuration réelle avant toute modification.

Les paramètres doivent être :

- Externalisés.
- Documentés.
- Validés.
- Adaptés aux environnements.
- Séparés des secrets.

Étudier notamment :

- Les configurations Spring.
- Les profils.
- Les variables d'environnement.
- Les limites de concurrence.
- Les paramètres des moteurs.
- Les timeouts.
- Les workers.
- Les files Kafka.
- Les connexions PostgreSQL.
- Le cache.

Le déploiement doit rester reproductible.

Les modifications de Docker Compose, Dockerfiles, réseaux et variables d'environnement doivent être accompagnées d'une
documentation claire.

Ne pas introduire Kubernetes ou une architecture distribuée plus complexe sans justification.

---

# 23. Documentation technique attendue

Maintenir une documentation structurée :

```text
docs/
  audit/
  architecture/
    overview.md
    core-architecture.md
    engine-architecture.md
    integration-architecture.md
    data-model.md
    multi-tenancy.md
  optimization/
    cpsat-analysis.md
    benchmarks.md
    performance-decisions.md
  applications/
    edyra/
    workforce/
    dispatch/
    aps/
  operations/
    deployment.md
    configuration.md
    monitoring.md
    troubleshooting.md
  decisions/
    ADR-001-...
```

Les documents doivent refléter le code réellement implémenté.

Ne jamais présenter comme existante une fonctionnalité qui n'est encore qu'une proposition.

Les décisions architecturales importantes doivent être enregistrées sous forme d'ADR (Architecture Decision Records).

Chaque ADR doit expliquer :

- Le contexte.
- Le problème.
- Les options étudiées.
- La décision.
- Les conséquences.
- Les compromis.

---

# 24. Méthode de travail obligatoire pour Claude Code

Claude Code doit travailler comme un architecte et un ingénieur senior responsable du résultat final.

## Étape 1 — Comprendre

- Identifier les dépôts.
- Lire les README.
- Examiner les POM.
- Examiner les configurations.
- Parcourir les packages.
- Identifier les points d'entrée.
- Exécuter les tests disponibles.
- Comprendre les flux métier.

Ne pas commencer par modifier du code.

## Étape 2 — Diagnostiquer

Pour chaque problème :

- Décrire le problème.
- Identifier sa cause.
- Identifier les composants concernés.
- Évaluer son impact.
- Évaluer sa priorité.
- Identifier les risques.

## Étape 3 — Concevoir

Pour chaque amélioration importante :

- Présenter la solution recommandée.
- Comparer les alternatives pertinentes.
- Expliquer les bénéfices.
- Identifier les changements.
- Identifier les impacts.
- Définir les tests.

## Étape 4 — Planifier

Définir :

- Les tâches.
- Leur ordre.
- Les dépendances.
- Les fichiers concernés.
- Les changements de données.
- Les modifications de contrats.
- Les critères d'acceptation.

## Étape 5 — Implémenter

Effectuer les changements nécessaires.

Ne pas se limiter à produire des recommandations lorsque la tâche consiste à implémenter.

Ne pas laisser des TODO à la place de fonctionnalités demandées.

Ne pas introduire de code temporaire présenté comme une solution finale.

## Étape 6 — Vérifier

Exécuter les tests adaptés.

Vérifier :

- La compilation.
- Les tests unitaires.
- Les tests d'intégration.
- Les contrats.
- La sécurité.
- Le multi-tenancy.
- Les performances.
- Les scénarios métier.

## Étape 7 — Documenter

Mettre à jour les documents et les configurations.

## Étape 8 — Rapporter

À la fin de chaque phase, fournir un rapport indiquant :

- Les changements effectués.
- Les fichiers créés.
- Les fichiers modifiés.
- Les fichiers supprimés.
- Les décisions prises.
- Les tests exécutés.
- Les résultats obtenus.
- Les performances avant/après.
- Les problèmes restants.
- Les recommandations pour la phase suivante.

---

# 25. Règles de qualité du code

Les règles suivantes doivent être appliquées :

1. Respecter les conventions Java du projet.
2. Préserver les signatures publiques lorsqu'elles restent pertinentes.
3. Ne pas conserver une signature uniquement par habitude si une meilleure conception est nécessaire.
4. Utiliser des noms explicites.
5. Éviter les méthodes trop longues et les classes surchargées.
6. Éviter les duplications.
7. Éviter les abstractions prématurées.
8. Éviter les dépendances circulaires.
9. Utiliser les interfaces lorsqu'elles apportent un réel découplage.
10. Ajouter des validations cohérentes.
11. Ajouter des logs utiles.
12. Ne jamais exposer de secrets ou de données sensibles dans les logs.
13. Documenter les composants complexes.
14. Ajouter des tests aux nouvelles fonctionnalités.
15. Supprimer le code obsolète lorsqu'il n'est plus utilisé.
16. Ne pas introduire de dépendances inutiles.
17. Privilégier la performance sans sacrifier la correction métier.
18. Respecter les standards de sécurité.
19. Ne pas contourner les contrôles tenant.
20. Maintenir une documentation cohérente avec l'implémentation.

---

# 26. Priorisation des travaux

Les problèmes doivent être classés selon les catégories suivantes :

| Priorité | Signification                                                               |
|----------|-----------------------------------------------------------------------------|
| P0       | Blocage, défaut critique, risque de sécurité ou impossibilité de poursuivre |
| P1       | Problème majeur d'architecture, performance ou fiabilité                    |
| P2       | Amélioration importante de maintenabilité ou réutilisabilité                |
| P3       | Amélioration fonctionnelle ou technique complémentaire                      |

L'ordre des phases décrit la stratégie générale. La priorité réelle des tâches doit être déterminée par l'audit.

Une faiblesse critique découverte dans EDYRA peut justifier un traitement avant une optimisation secondaire du Core.

---

# 27. Definition of Done

Une phase est terminée uniquement lorsque :

- Les objectifs de la phase sont atteints.
- Les fonctionnalités attendues sont implémentées.
- Les tests nécessaires passent.
- Les régressions sont traitées.
- La sécurité est vérifiée.
- Le multi-tenancy est vérifié.
- Les performances sont mesurées lorsque pertinent.
- La documentation est mise à jour.
- Les configurations sont cohérentes.
- Les décisions importantes sont documentées.
- Le rapport de phase est disponible.

Une compilation réussie ne suffit pas à déclarer une phase terminée.

---

# 28. Ordre d'exécution global

| Phase | Intitulé             | Résultat attendu                    |
|-------|----------------------|-------------------------------------|
| P0    | Audit complet        | Connaissance exacte de l'existant   |
| P1    | Architecture et Core | Core générique et modulaire         |
| P2    | Optimisation CP-SAT  | Performances améliorées et mesurées |
| P3    | Exécution asynchrone | Jobs fiables et observables         |
| P4    | Intégration EDYRA    | Application scolaire optimisée      |
| P5    | Moteurs              | Stratégie multi-moteurs maîtrisée   |
| P6    | Workforce            | Nouvelle application métier         |
| P7    | Dispatch / Field     | Planification des interventions     |
| P8    | APS                  | Ordonnancement industriel           |
| P9    | Maintenance / Supply | Extensions futures                  |

Cet ordre est une feuille de route. Les dépendances réelles et les résultats de l'audit peuvent justifier des
ajustements.

---

# 29. Instructions initiales à Claude Code

Claude Code doit commencer par P0.

La première mission est un audit approfondi des dépôts ISYGO Plan et EDYRA.

Il doit :

1. Identifier les dépôts et leurs modules.
2. Lire et comprendre l'architecture actuelle.
3. Identifier les fonctionnalités existantes.
4. Comprendre les flux de planification.
5. Analyser les moteurs et les modèles CP-SAT.
6. Analyser l'intégration EDYRA.
7. Analyser Kafka, PostgreSQL, Redis et le multi-tenancy lorsqu'ils sont présents.
8. Examiner les tests et les performances.
9. Identifier les défauts et les opportunités d'amélioration.
10. Proposer une architecture cible.
11. Construire un plan détaillé de transformation.

Pendant P0, ne pas modifier le code.

À la fin de P0, présenter les résultats et la stratégie recommandée.

Après validation de l'architecture et du plan de transformation, poursuivre les phases d'implémentation.

Les changements techniques ne doivent pas être limités par une volonté artificielle de conserver le code actuel.

Si une refonte complète d'un composant est techniquement plus pertinente qu'une succession de corrections, elle doit
être proposée et justifiée.

Les tâches locales et réversibles peuvent être exécutées dans le cadre du plan validé sans demander une approbation pour
chaque fichier.

Les changements ayant un impact majeur sur les données, les contrats partagés ou le périmètre produit doivent être
explicitement signalés avant leur application.

---

# 30. Vision finale et règle fondamentale

ISYGO Plan doit devenir un moteur de planification générique, robuste, performant et réutilisable.

EDYRA doit devenir une application scolaire complète, fiable et capable d'exploiter efficacement les capacités de ce
moteur.

Les futures applications doivent pouvoir utiliser les mêmes capacités communes sans dupliquer les mécanismes
fondamentaux.

Le projet ne doit pas être prisonnier de ses choix techniques initiaux.

Le code existant représente un investissement et une source de connaissance, mais il ne doit jamais empêcher une
amélioration architecturale ou technique pertinente.

**La règle fondamentale du projet est la suivante :**

> Préserver la valeur métier, améliorer l'architecture, optimiser les performances, maximiser la réutilisabilité et
> construire les meilleurs produits possibles. Tout changement technique pertinent est autorisé, y compris une refonte
> ou
> une réécriture ciblée ou complète, dès lors que son bénéfice est démontré et que sa validation est rigoureuse.

**Claude Code doit agir comme le Principal Architect responsable de la qualité finale de la plateforme, et non comme un
simple développeur chargé de préserver l'implémentation historique.**