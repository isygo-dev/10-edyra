# US-13 — Vérifier l’adéquation transport et sécurité

L’écran `edyra-pilot/transport/safety` rapproche les affectations actives par
circuit, signale les lieux de prise en charge/dépose et coordonnées manquants,
et affiche les responsables renseignés sur les affectations. Les incidents
`REPORTED` et `INVESTIGATING` sont listés avec leur responsable ; une action
ouvre le registre de conformité pour leur attribution ou leur mise à jour.

Les affectations détaillées et le rapprochement sont réservés aux rôles
`DIRECTOR`, `ADMIN` et `TRANSPORT_MANAGER`. La carte géographique générale
utilise les centroïdes de villes, pas les adresses de domicile.

## Sources et limites

Le modèle actuel ne contient pas de référentiel de circuits ou d’arrêts, de
véhicules ni de capacités autorisées. Les lieux d’arrêt sont du texte libre ;
les colonnes véhicule et capacité indiquent donc « Non configuré » et aucune
surcapacité n’est déduite du nombre d’affectations. Les coordonnées manquantes
sont comptées, mais ne permettent pas de vérifier la conformité d’un arrêt.

Le registre d’incidents ne comporte pas de type ni de lien vers une affectation
ou un circuit. L’écran affiche donc les incidents ouverts du registre général,
sans les présenter comme des incidents de transport confirmés. Leur attribution
est celle du champ responsable existant. L’ajout d’un référentiel d’incidents
transport et de liens explicites reste nécessaire pour un rapprochement fiable.

La simulation existante ne calcule aucun itinéraire routier ni temps de trajet.
Elle affiche seulement les volumes d’affectations actifs/inactifs par circuit ;
aucune source de cartographie ou de calcul de durée n’est intégrée.
