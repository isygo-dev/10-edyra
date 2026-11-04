# EDYRA PILOT — User Stories prioritaires

**Version :** 1.0  
**Date :** 2 novembre 2026  
**Objectif :** couvrir les scénarios de direction prioritaires à partir des menus PILOT, en distinguant les prérequis de
fiabilité des fonctions de pilotage avancées.

## Règles de priorisation

- **P0 — Indispensable au pilote de direction :** qualité des indicateurs, sécurité et suivi opérationnel de base.
- **P1 — Couverture décisionnelle :** admissions, résultats, capacité, ressources et principaux services.
- **P2 — Extension maîtrisée :** conformité avancée, amélioration continue et planification prévisionnelle.

Une story n’est considérée comme livrée que lorsque ses critères d’acceptation sont démontrés avec des rôles et données
représentatifs. La présence d’un écran ou d’un champ n’est pas une preuve d’exécution d’un workflow ni d’une
intégration.

## P0 — Indispensable au pilote de direction

### US-01 — Comprendre les indicateurs affichés

**En tant que** directeur d’établissement, **je veux** consulter la définition, la période, la source et la date de mise
à jour de chaque indicateur, **afin de** prendre une décision sur une base interprétable.

**Critères d’acceptation**

- Chaque KPI publié possède une formule, une population, des exclusions, une unité, un responsable et une source
  approuvés.
- L’interface indique s’il s’agit d’un instantané, d’une période, d’une cohorte ou d’une prévision, ainsi que la
  dernière mise à jour réussie.
- Une donnée manquante, périmée ou indisponible est distinguée d’une vraie valeur égale à zéro.
- Les comparaisons affichent les deux périodes et signalent quand la période de référence ne permet pas de calculer un
  écart.

### US-02 — Préparer le brief quotidien de direction

**En tant que** directeur, **je veux** voir les exceptions urgentes, échéances et événements de la journée dans un brief
priorisé, **afin de** savoir où agir avant les réunions et l’ouverture de l’établissement.

**Critères d’acceptation**

- Le brief regroupe les absences ou incidents à traiter, les actions en retard et les événements de calendrier
  pertinents.
- Chaque élément affiche son statut, son niveau de priorité, son responsable et sa date cible lorsqu’ils sont
  disponibles.
- L’utilisateur autorisé peut ouvrir le dossier source et enregistrer une action ou une clôture.
- Les données sensibles ne sont visibles qu’aux rôles autorisés ; les erreurs de chargement et données périmées sont
  explicitement signalées.

### US-03 — Suivre les absences répétées et les actions de bien-être

**En tant que** responsable de vie scolaire, **je veux** repérer les absences ou retards répétés et suivre les actions
associées, **afin de** coordonner une réponse précoce et vérifier son résultat.

**Critères d’acceptation**

- La recherche peut être filtrée par période, classe et statut de justification selon les droits de l’utilisateur.
- Les règles de répétition et d’escalade sont configurables et approuvées par l’établissement.
- Chaque suivi conserve un responsable, une échéance, les actions réalisées et un état de résolution.
- Les informations de santé ou de situation individuelle ne sont jamais révélées dans un tableau agrégé destiné à un
  rôle non autorisé.

### US-04 — Suivre les inscriptions et la capacité des classes

**En tant que** directeur ou responsable des admissions, **je veux** comparer les inscriptions en cours et les
réinscriptions avec la capacité validée par niveau et classe, **afin de** planifier les affectations et les ouvertures
de classes.

**Critères d’acceptation**

- Les effectifs distinguent les statuts d’inscription selon une définition approuvée.
- La capacité cible est configurable par une personne autorisée et sa source est visible.
- Les classes proches ou au-delà de leur capacité sont signalées ; aucune capacité inconnue n’est traitée comme
  illimitée ou nulle.
- Les dossiers en attente et les changements d’affectation sont accessibles aux rôles autorisés avec un historique
  d’action.

### US-05 — Comparer budget et activité financière sur le même périmètre

**En tant que** directeur ou responsable financier, **je veux** comparer budget approuvé, réalisé et recettes sur une
période et un exercice clairement définis, **afin de** préparer les arbitrages sans mélanger des périmètres différents.

**Critères d’acceptation**

- L’écran indique l’exercice, la période, la devise et la nature de chaque montant (prévision, engagé, payé/encaissé ou
  autre définition retenue).
- Les valeurs budgétaires comparées couvrent le même exercice et le même périmètre organisationnel.
- Les écarts absolus et relatifs sont calculés selon une formule documentée ; une base nulle affiche « non calculable »
  plutôt qu’un pourcentage trompeur.
- Les transactions ou agrégats peuvent être rapprochés avec les sources autorisées avant validation.

### US-06 — Respecter les rôles et protéger les données

**En tant que** administrateur de l’établissement, **je veux** appliquer des habilitations par rôle et tracer les accès
sensibles, **afin de** permettre la délégation sans exposer inutilement les données des élèves et familles.

**Critères d’acceptation**

- Les rôles de direction, administration, finance, enseignement et vie scolaire sont testés sur les actions et données
  pertinentes.
- Les données de santé, incidents, coordonnées familiales et résultats individuels sont protégées par les droits
  appropriés.
- Les consultations et exports sensibles sont traçables selon la politique approuvée.
- Les règles de conservation, rectification et suppression sont documentées et testées pour le périmètre activé.

## P1 — Couverture décisionnelle des parcours métier

### US-07 — Analyser une campagne d’admission

**En tant que** responsable des admissions ou de la communication, **je veux** suivre les prospects par source, campagne
et étape, **afin de** comprendre quels parcours conduisent à une inscription confirmée.

**Critères d’acceptation**

- Le parcours distingue au minimum demande, visite, candidature, offre, confirmation et paiement si ces étapes
  s’appliquent à l’établissement.
- Les changements d’étape et leurs dates sont historisés ; la cohorte et la source sont conservées sans double comptage.
- Les taux de passage comparent des populations et périodes définies de façon cohérente.
- Le coût par inscription et le ROI ne sont affichés que si les dépenses sont rapprochées et une règle d’attribution
  approuvée.
- L’accès aux coordonnées et préférences de contact respecte le consentement et les habilitations.

### US-08 — Conduire la revue pédagogique de fin de période

**En tant que** directeur ou responsable pédagogique, **je veux** comparer les résultats par période, niveau, classe et
matière, **afin de** identifier les écarts et suivre les actions d’amélioration.

**Critères d’acceptation**

- Les résultats utilisent les périodes et règles de calcul approuvées par l’établissement.
- Une comparaison n’est proposée que si les populations et évaluations sont comparables ; les références externes sont
  identifiées et sourcées.
- Les vues agrégées ne révèlent pas d’élèves individuels à des rôles non habilités.
- Une action d’amélioration peut être associée à un responsable et à une période de réévaluation.
- La revue permet de comparer la période suivante aux valeurs de référence et aux actions engagées.

### US-09 — Détecter les conflits d’emploi du temps et organiser les remplacements

**En tant que** responsable de la planification, **je veux** être alerté des conflits de classe, enseignant ou salle et
rechercher un remplacement compatible, **afin de** maintenir la continuité des cours.

**Critères d’acceptation**

- Un conflit est détecté avant publication ou validation et identifie les créneaux et ressources concernés.
- Les contraintes prises en compte (disponibilité, matière, capacité, horaires) sont explicites.
- Le remplacement proposé ne crée pas un nouveau conflit connu et reste soumis à validation par un rôle autorisé.
- Les changements publiés sont historisés et communiqués aux personnes concernées selon les canaux activés.

### US-10 — Planifier l’utilisation des locaux

**En tant que** directeur ou responsable des locaux, **je veux** comparer les heures planifiées à la capacité réelle de
chaque salle, **afin de** repérer les tensions et les locaux sous-utilisés.

**Critères d’acceptation**

- La capacité, les équipements, les périodes disponibles et l’occupation planifiée sont renseignés ou présentés comme
  indisponibles.
- Les indicateurs distinguent un statut de salle (libre/occupée) d’un taux calculé à partir des créneaux ou des
  places-heures.
- L’utilisateur peut filtrer par période, type de salle et site si plusieurs sites sont configurés.
- Les résultats aident à documenter une décision d’aménagement ou d’investissement sans prétendre à un calcul lorsque
  les données manquent.

### US-11 — Équilibrer la charge de travail et les besoins en personnel

**En tant que** directeur ou responsable RH, **je veux** consulter les effectifs et charges de travail par rôle ou
service, **afin de** anticiper les déséquilibres, remplacements et besoins de recrutement.

**Critères d’acceptation**

- Les heures planifiées sont distinguées du temps contractuel et des absences lorsque ces données sont disponibles.
- Les filtres par service, période et catégorie de personnel respectent les habilitations.
- Les écarts sont présentés avec leur définition et ne sont pas interprétés comme une évaluation individuelle de
  performance.
- Les hypothèses de capacité et de couverture des cours sont visibles.

### US-12 — Rapprocher réservations, repas servis et facturation de cantine

**En tant que** responsable de cantine, **je veux** rapprocher les réservations, repas servis et écritures financières,
**afin de** traiter les écarts et suivre le service.

**Critères d’acceptation**

- Le rapprochement identifie les réservations annulées, absentes, servies ou non rapprochées.
- Les écritures de débit, paiement et remboursement sont consultables par période et devise.
- Les soldes ou factures ne sont affichés que si les règles comptables et l’intégration nécessaires sont validées.
- Les alertes liées aux allergènes ou restrictions sont limitées aux personnes qui en ont besoin pour le service.

### US-13 — Vérifier l’adéquation transport et sécurité

**En tant que** responsable de transport, **je veux** comparer les affectations aux arrêts, véhicules et capacités
autorisés, **afin de** réduire les situations de surcharge et gérer les exceptions.

**Critères d’acceptation**

- Les affectations peuvent être rapprochées d’un circuit, d’un arrêt, d’un véhicule et d’une capacité si ces objets sont
  activés.
- Les surcapacités, données manquantes et incidents signalés sont visibles et attribuables à un responsable.
- La carte n’expose pas les adresses précises à des rôles qui n’en ont pas besoin.
- Toute fonctionnalité d’itinéraire ou de temps de trajet affiche ses sources et limites.

### US-14 — Produire un rapport fiable et contrôlé

**En tant que** directeur, **je veux** générer un rapport filtré par période et population avec sa provenance, **afin de
** préparer une réunion ou un bilan réglementaire.

**Critères d’acceptation**

- Le rapport affiche les filtres, date de génération, source et limites des données.
- Les exports respectent les droits d’accès et n’incluent que les champs nécessaires.
- La génération échouée ou partielle est signalée clairement et ne donne pas un document présenté comme complet.
- Les exports sensibles sont journalisés et les envois périodiques ne sont activés qu’après validation des
  destinataires.

### US-15 — Vérifier la livraison des communications

**En tant que** responsable de communication, **je veux** cibler un groupe autorisé et voir l’état de livraison des
messages, **afin de** confirmer que les informations importantes ont atteint leur public.

**Critères d’acceptation**

- Avant l’envoi, l’utilisateur voit le groupe, le nombre de destinataires et les règles de consentement applicables.
- Les messages distinguent brouillon, programmé, envoyé, livré, échoué et lu uniquement si le canal fournit réellement
  ces états.
- Les échecs peuvent être corrigés ou relancés par un rôle autorisé ; les actions sont historisées.
- Les coordonnées et réponses ne sont pas exposées au-delà du besoin opérationnel.

### US-16 — Suivre les obligations de conformité

**En tant que** référent conformité, **je veux** suivre les obligations, échéances, preuves et actions correctives, *
*afin de** préparer les audits et réduire les retards.

**Critères d’acceptation**

- Chaque obligation possède un responsable, une échéance, un statut et les références de preuve attendues.
- Les échéances à venir et en retard sont visibles au rôle responsable et à la direction selon les droits.
- Les preuves et modifications sont historisées ; les exports d’audit sont contrôlés.
- Les durées de conservation et règles d’accès sont définies pour les documents sensibles.

## P2 — Extension et amélioration continue

### US-17 — Convertir les enquêtes en actions d’amélioration

**En tant que** directeur ou responsable de service, **je veux** analyser les réponses aux enquêtes et assigner des
actions, **afin de** mesurer l’expérience des familles, élèves et personnels et d’y répondre.

**Critères d’acceptation**

- Le taux de réponse est affiché avec le nombre de personnes invitées et la période.
- Les résultats sont agrégés et masqués lorsque le groupe est trop petit pour préserver la confidentialité.
- Une action issue d’un résultat possède un responsable, une échéance et un état.
- Une synthèse de clôture peut être communiquée aux groupes concernés.

### US-18 — Piloter le portefeuille de projets d’établissement

**En tant que** membre de l’équipe de direction, **je veux** suivre les jalons, responsables, risques, budgets et
bénéfices attendus des projets, **afin de** prioriser les initiatives et rendre compte de leur avancement.

**Critères d’acceptation**

- La vue portefeuille distingue les projets actifs, en risque, en retard, terminés et suspendus.
- Chaque jalon possède une échéance, un responsable et un état de réalisation.
- Les coûts prévus et réalisés sont comparables sur un même périmètre.
- Le résultat ou bénéfice attendu est défini et évalué à la clôture du projet.

### US-19 — Comparer des scénarios de rentrée ou d’investissement

**En tant que** directeur, **je veux** comparer des scénarios d’effectifs, classes, personnel, locaux et budget, **afin
de** préparer une décision pluriannuelle avec ses hypothèses et risques.

**Critères d’acceptation**

- Chaque scénario expose les hypothèses, la période, les données de départ et les limites.
- Les projections sont comparées aux résultats observés lorsqu’un historique suffisant existe.
- Les utilisateurs peuvent enregistrer plusieurs scénarios sans écraser les données réelles.
- Les résultats sont présentés comme des estimations, avec validation humaine obligatoire avant décision.

## Dépendances et ordre conseillé

1. **US-01 et US-06** sont des fondations transversales : définitions des indicateurs, fraîcheur et protection des
   données.
2. **US-02, US-03, US-04 et US-05** rendent le pilote immédiatement utile au quotidien et couvrent les décisions les
   plus fréquentes.
3. **US-07 à US-16** ajoutent les parcours spécialisés et nécessitent leurs données sources, intégrations et
   responsables métier.
4. **US-17 à US-19** viennent après la qualité des données, l’historique, les règles de gouvernance et la capacité des
   équipes à maintenir les hypothèses.

## Definition of Done transversale

- Les critères sont testés avec au moins un jeu de données valide, un cas vide, un cas incomplet et un cas non autorisé.
- Les rôles et accès sont validés par les responsables métier, notamment pour les données sensibles.
- Les périodes, sources, calculs et états de fraîcheur sont visibles et documentés.
- Les parcours sont utilisables au clavier, adaptés aux langues actives et aux petits écrans.
- Les erreurs sont explicites ; aucun échec ne se transforme silencieusement en valeur zéro ou en succès apparent.

### Documents de référence

- `03-EDYRA PILOT - Navigation.html`
- `03-EDYRA PILOT - Cockpit stratégique.html`
- `EDYRA-PILOT-MENU-AND-DIRECTOR-WORKFLOW-ASSESSMENT.md`
