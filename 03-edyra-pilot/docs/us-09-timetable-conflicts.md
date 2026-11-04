# US-09 — Conflits d’emploi du temps et remplacements

## Règles vérifiées

La publication d’un emploi du temps `DRAFT` est refusée par le service si la validation signale un conflit. Chaque
conflit expose les identifiants des deux créneaux, la ressource et la classe concernées, ainsi que les jours et horaires
des séances en conflit. La validation vérifie :

- la période de validité et les heures, alignées sur la grille de cinq minutes ;
- les chevauchements de classe, d’enseignant et de salle, pour les emplois du temps `ACTIVE` et `DRAFT` dont les
  périodes se recouvrent ;
- le statut actif de la classe et de l’enseignant ; le personnel lié à l’enseignant doit être `ACTIVE` ou `PROBATION` (
  les statuts de congé, suspension et fin de contrat le rendent indisponible) ;
- la compatibilité enseignant/matière, fondée sur la matière principale ou secondaire du profil de personnel ;
- la disponibilité de la salle et une capacité au moins égale à `maxStudents`, ou à l’effectif inscrit si cette capacité
  n’est pas renseignée ;
- les horaires hebdomadaires récurrents : une collision n’est signalée que si les périodes de validité contiennent
  effectivement au moins une occurrence du jour concerné.

Les créneaux `CANCELLED` et `POSTPONED` ne réservent pas de ressources. La disponibilité des enseignants est déterminée
par les statuts de l’enseignant et de son personnel lié ; il n’existe pas de calendrier d’absences distinct.

## Remplacement et historique

Pour un emploi du temps actif, l’API propose uniquement des couples enseignant/salle qui respectent les mêmes règles.
Une demande reste `PENDING_APPROVAL`; son approbation revalide les ressources et met à jour le créneau dans une
transaction. Les rôles `DIRECTOR`, `ADMIN` et `PLANNING_MANAGER` peuvent approuver ou rejeter une demande. Les
modifications approuvées, publications et clôtures sont historisées.

Les routes de validation, de recherche de candidats, de demande/décision et d’historique sont exposées sous
`/api/v1/private/timetable`. L’écran de planning permet de valider avant publication, de soumettre un remplacement et de
traiter les demandes.

## Limite de communication

Le projet expose des réglages email/push/SMS, mais aucun service d’envoi de notification n’est actuellement câblé dans
le module pilote. L’historique est conservé et les décisions sont visibles dans l’écran de planning, mais l’envoi aux
personnes concernées par les canaux activés reste à intégrer à l’adaptateur de notification de l’application.
