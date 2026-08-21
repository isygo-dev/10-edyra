# EDYRA — Spécification fonctionnelle (Brouillon)

> **Statut** : Brouillon de travail — à valider avec les parties prenantes
> **Version** : 0.1
> **Périmètre** : 4 modules (Core, Sync, Pass, Light) — 4 profils d'acteurs

---

## 1. Vue d'ensemble

EDYRA est un écosystème digital unique qui connecte les quatre acteurs d'un
établissement scolaire — **Direction**, **Enseignants**, **Élèves**,
**Familles** — autour de données partagées et fiables.

Chaque acteur accède à un espace dédié (module), mais toutes les données
(élèves, classes, notes, absences, communications) circulent dans une base
commune, évitant la double saisie et les informations contradictoires.

```
                     ┌────────────┐
                     │   EDYRA    │
                     │   (Core)   │
                     └─────┬──────┘
        ┌──────────┬───────┴───────┬──────────┐
   Direction   Enseignants     Élèves      Familles
     (Core)       (Sync)        (Pass)       (Pass)
```

---

## 2. Acteurs

| Acteur          | Rôle principal          | Verbe clé     | Module principal |
|-----------------|-------------------------|---------------|------------------|
| **Direction**   | Piloter l'établissement | *Piloter*     | EDYRA Core       |
| **Enseignants** | Enseigner, évaluer      | *Enseigner*   | EDYRA Sync       |
| **Élèves**      | Suivre sa scolarité     | *Progresser*  | EDYRA Pass       |
| **Familles**    | Accompagner l'enfant    | *Accompagner* | EDYRA Pass       |

Tous les acteurs peuvent également utiliser **EDYRA Light** (version mobile
allégée) en complément de leur module principal.

### 2.1 Direction

- **Qui** : Chef d'établissement, adjoints, secrétariat, vie scolaire
- **Objectif** : avoir une vision globale et fiable pour décider
- **Douleur actuelle** : données éclatées entre plusieurs outils, manque de
  visibilité en temps réel

### 2.2 Enseignants

- **Qui** : Professeurs, professeurs principaux
- **Objectif** : passer moins de temps sur l'administratif, plus sur la
  pédagogie
- **Douleur actuelle** : saisie de notes fastidieuse, suivi de compétences
  peu outillé

### 2.3 Élèves

- **Qui** : Élèves de l'établissement (tous niveaux)
- **Objectif** : suivre sa progression, comprendre ses résultats
- **Douleur actuelle** : accès limité et tardif à ses propres informations

### 2.4 Familles

- **Qui** : Parents / responsables légaux
- **Objectif** : rester informés et communiquer facilement avec l'école
- **Douleur actuelle** : informations dispersées (papier, email, appels),
  manque de réactivité

---

## 3. Modules

### 3.1 EDYRA Core — *Piloter*

**Acteur(s)** : Direction (+ vie scolaire, secrétariat en accès restreint)

**Objectif du module** : cockpit stratégique à 360° pour piloter
l'établissement et décider avec des données fiables.

#### Fonctionnalités

- Tableaux de bord personnalisables (effectifs, résultats, absentéisme,
  finances)
- Vue consolidée multi-classes / multi-niveaux
- Gestion des ressources (salles, emplois du temps, personnel)
- Gestion administrative des classes et des groupes
- Statistiques et rapports exportables (PDF / Excel)
- Alertes automatiques (décrochage, absentéisme répété, retard de saisie)
- Gestion des droits d'accès par profil

#### Actions utilisateur (draft)

| Action                                | Description                      | Priorité |
|---------------------------------------|----------------------------------|----------|
| Consulter le tableau de bord          | Vue synthétique en un coup d'œil | Must     |
| Filtrer par classe / niveau / période | Affiner l'analyse                | Must     |
| Générer un rapport                    | Export PDF/Excel d'un indicateur | Must     |
| Créer / modifier une classe           | Gestion administrative           | Must     |
| Configurer les droits d'accès         | Attribuer des rôles              | Should   |
| Recevoir une alerte                   | Notification sur seuil défini    | Should   |
| Comparer deux périodes                | Analyse d'évolution              | Could    |

#### Questions ouvertes

- Quels indicateurs sont prioritaires pour la V1 du tableau de bord ?
- Faut-il un module finances complet ou juste un import/export ?

---

### 3.2 EDYRA Sync — *Enseigner*

**Acteur(s)** : Enseignants

**Objectif du module** : espace de travail quotidien de l'enseignant :
notes, compétences, séances, évaluations.

#### Fonctionnalités

- Carnet de notes intelligent (saisie rapide, calcul automatique des moyennes)
- Évaluation par compétences (grilles personnalisables)
- Gestion des séances et des contenus pédagogiques
- Appréciations individuelles et collectives
- Cahier de texte numérique
- Gestion des absences en classe (appel)
- Messagerie avec élèves / familles (encadrée)

#### Actions utilisateur (draft)

| Action                               | Description                     | Priorité |
|--------------------------------------|---------------------------------|----------|
| Saisir une note                      | Ajout rapide sur une évaluation | Must     |
| Faire l'appel                        | Marquer les absences/retards    | Must     |
| Créer une évaluation                 | Définir barème et compétences   | Must     |
| Rédiger une appréciation             | Bulletin trimestriel/semestriel | Must     |
| Publier un contenu de séance         | Cahier de texte numérique       | Should   |
| Envoyer un message à une famille     | Communication ciblée            | Should   |
| Suivre la progression par compétence | Vue élève ou classe             | Could    |

#### Questions ouvertes

- Les grilles de compétences sont-elles standard ou paramétrables par
  établissement ?
- Faut-il un mode hors-ligne pour l'appel en classe ?

---

### 3.3 EDYRA Pass — *Progresser / Accompagner*

**Acteur(s)** : Élèves et Familles (parents)

**Objectif du module** : espace unique pour consulter la scolarité et
communiquer avec l'établissement.

#### Fonctionnalités

- Consultation des notes et bulletins en temps réel
- Suivi des absences et retards
- Agenda partagé (emploi du temps, devoirs, événements)
- Messagerie sécurisée avec les enseignants / l'administration
- Notifications (nouvelle note, absence, message, événement)
- Signature électronique de documents (mots, autorisations)
- Vue différenciée élève / parent (droits distincts)

#### Actions utilisateur (draft)

| Action                    | Description                       | Priorité | Acteur          |
|---------------------------|-----------------------------------|----------|-----------------|
| Consulter ses notes       | Vue temps réel par matière        | Must     | Élève / Famille |
| Consulter le bulletin     | Version consolidée par période    | Must     | Élève / Famille |
| Voir l'emploi du temps    | Vue jour/semaine                  | Must     | Élève / Famille |
| Justifier une absence     | Envoi d'un justificatif           | Must     | Famille         |
| Envoyer un message        | Contact enseignant/administration | Should   | Famille         |
| Recevoir une notification | Push/email sur événement          | Should   | Élève / Famille |
| Signer un document        | Autorisation, mot de la direction | Could    | Famille         |

#### Questions ouvertes

- Le module doit-il être scindé en deux interfaces (élève / parent) ou une
  seule avec vues conditionnelles ?
- Quel niveau de détail est visible par l'élève selon son âge/niveau ?

---

### 3.4 EDYRA Light — *Mobile*

**Acteur(s)** : Tous (Direction, Enseignants, Élèves, Familles) — usage
complémentaire, en situation de mobilité

**Objectif du module** : accès rapide aux informations essentielles,
partout, avec un minimum de friction.

#### Fonctionnalités

- Interface allégée, chargement rapide
- Notifications push intelligentes
- Accès hors-ligne aux informations clés (dernier état synchronisé)
- Validation rapide des absences (enseignant / direction)
- Résumé quotidien ("aujourd'hui à l'école")

#### Actions utilisateur (draft)

| Action                         | Description                        | Priorité |
|--------------------------------|------------------------------------|----------|
| Recevoir une notification push | Alerte en temps réel               | Must     |
| Consulter le résumé du jour    | Vue condensée personnalisée        | Must     |
| Valider une absence en un tap  | Action rapide enseignant/direction | Should   |
| Consulter en mode hors-ligne   | Dernières données synchronisées    | Could    |

#### Questions ouvertes

- Application native (iOS/Android) ou PWA ?
- Quel sous-ensemble de fonctionnalités de Core/Sync/Pass est repris en
  mode "light" ?

---

## 4. Matrice acteurs × modules

| Module      |   Direction   |     Enseignants     |   Élèves    |  Familles   |
|-------------|:-------------:|:-------------------:|:-----------:|:-----------:|
| EDYRA Core  |  ● Principal  | ○ Lecture partielle |      —      |      —      |
| EDYRA Sync  | ○ Supervision |     ● Principal     |      —      |      —      |
| EDYRA Pass  |       —       |    ○ Messagerie     | ● Principal | ● Principal |
| EDYRA Light |       ●       |          ●          |      ●      |      ●      |

`●` accès complet / usage principal — `○` accès partiel ou secondaire —
`—` non concerné

---

## 5. Prochaines étapes

- [ ] Valider le périmètre exact de chaque module avec les futurs
  utilisateurs (atelier par profil)
- [ ] Prioriser les fonctionnalités "Must / Should / Could" par module
- [ ] Définir les règles de gestion des droits (qui voit quoi, qui modifie
  quoi)
- [ ] Spécifier les intégrations externes (ex. logiciels de comptabilité,
  messagerie académique, ENT existant)
- [ ] Définir les parcours utilisateurs détaillés (user flows) module par
  module

