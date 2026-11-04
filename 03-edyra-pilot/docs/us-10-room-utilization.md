# US-10 — Planifier l’utilisation des locaux

L’écran `edyra-pilot/room-utilization` compare, sur une période, les créneaux
récurrents actifs et les brouillons, par type de salle et par site lorsqu’au
moins deux sites sont configurés. Les heures planifiées des emplois du temps
actifs et des brouillons restent séparées. Le statut opérationnel de la salle
(libre, occupée, maintenance, fermée) est distinct de l’occupation planifiée à
l’instant présent.

## Données et indicateurs

- `SchoolSite` décrit un site scolaire et son fuseau IANA. Une salle peut lui
  être rattachée; un bâtiment n’est pas assimilé à un site.
- `Room.availabilityPeriods` décrit les plages hebdomadaires, éventuellement
  bornées par des dates. En l’absence de plages, la salle est considérée
  disponible 24 h/24 et 7 j/7. `Room.closedDates` retire les dates de fermeture
  du temps disponible. Les plages qui se chevauchent sont refusées.
- `TimeTableSlot.expectedHeadcount` enregistre l’effectif prévu, qui peut
  rester inconnu.
- Le taux horaire est le temps des créneaux actifs planifiés divisé par le
  temps disponible. Le taux en places-heures compare les effectifs planifiés
  multipliés par les durées à la capacité multipliée par le temps disponible.
  Les brouillons ne sont pas inclus dans ces taux.

Un indicateur reste indisponible si son dénominateur est nul, si la capacité
manque, ou si un effectif actif n’est pas renseigné. Le taux peut dépasser
100 % lorsque la planification dépasse la capacité temporelle déclarée; ce
dépassement est conservé comme signal de tension. Les fermetures réduisent le
dénominateur, sans effacer les créneaux planifiés qui y tombent.

Les créneaux récurrents sont comptés dans l’intersection de la période choisie
et des dates de validité de l’emploi du temps. L’occupation « maintenant » est
calculée avec le fuseau du site; elle est indisponible si le site ou son fuseau
n’est pas exploitable.

## API et configuration

Le rapport est exposé par `GET /api/v1/private/room/utilization` avec les
paramètres `from` et `to` au format ISO, ainsi que les filtres facultatifs
`type` et `site` (code du site). La gestion des sites est exposée par
`/api/v1/private/school-site`. Les validations vérifient le fuseau du site, le
rattachement d’une salle à un site du même tenant et la cohérence des plages
de disponibilité.

Le modèle utilise les tables JPA `T_SCHOOL_SITE`, `T_ROOM_AVAILABILITY` et
`T_ROOM_CLOSED_DATES`, ainsi que la colonne `SITE` de `T_ROOM`, qui référence
le code unique du site, et l’effectif prévu sur `T_TIME_TABLE_SLOT`. Le schéma
doit être mis à jour par le mécanisme de génération DDL configuré pour
l’environnement avant d’exposer la nouvelle version.
