# EDYRA PILOT — User stories : gestion administrative d'un établissement

Revue de l'implémentation PILOT (nov. 2026) au regard de la gestion administrative d'un établissement éducatif.
Ces stories couvrent les **scénarios manquants** ; les périmètres déjà implémentés (workflow d'inscription, dossier
élève, hub d'administration, sites, salles, emplois du temps, personnel, conformité) ne sont pas répétés.

Priorités : **P0** bloquant pour une rentrée complète · **P1** important · **P2** ultérieur.
Rôles : DIRECTOR, ADMIN (existants). Tous les écrans sont soumis aux habilitations et au périmètre du tenant.

| ID     | Titre                                             | Priorité |
|--------|---------------------------------------------------|----------|
| US-A01 | Ouverture et clôture d'année scolaire             | P0       |
| US-A02 | Réinscription et passage de classe en masse       | P0       |
| US-A03 | Frais de scolarité et facturation des familles    | P0       |
| US-A04 | Pièces obligatoires du dossier                    | P0       |
| US-A05 | Droits RGPD et exécution de la purge              | P0       |
| US-A06 | Documents administratifs délivrés                 | P1       |
| US-A07 | Vue famille, doublons et import en lot            | P1       |
| US-A08 | Personnes autorisées et consignes d'urgence       | P1       |
| US-A09 | Congés du personnel et remplacements              | P1       |
| US-A10 | Échéances de contrat et cycle de vie du personnel | P1       |
| US-A11 | Bulletins et décisions de conseil de classe       | P1       |
| US-A12 | Rôles, délégation et droits par site              | P1       |
| US-A13 | Examens et orientation                            | P2       |
| US-A14 | Inventaire et prêt de matériel                    | P2       |
| US-A15 | Registre des visiteurs                            | P2       |

---

## US-07 · Prospect et inscription : une frontière nette — implémentée

**En tant que** responsable des admissions, **je veux** que le suivi des prospects et celui des inscriptions
s'enchaînent
sans se recouvrir, **afin de** ne jamais saisir deux fois le même événement.

**Critères d'acceptation**

- Le prospect possède l'avant-dossier : demande, visite, candidature. L'inscription possède l'étude, l'offre, la place
  réservée, le paiement, la confirmation, la présence et les sorties ; le paiement n'existe que sur l'inscription.
- Un prospect ne fait qu'avancer ; il est perdu (motif obligatoire) ou converti ; un prospect clos n'est plus
  modifiable, un converti n'est jamais supprimé.
- Le genre et la date de naissance sont obligatoires dès l'étape candidature.
- La conversion, possible à la candidature, crée l'élève et l'inscription (statut candidature) en une opération ; elle
  réutilise l'élève de même nom et date de naissance et relie l'inscription vivante de la même année ; elle est refusée
  sans rien créer si aucune année scolaire ne convient.
- Le prospect garde le lien vers l'élève et l'inscription.
- Une inscription créée directement clôt comme convertis les prospects ouverts de même nom et même date de naissance ou
  e-mail, avec trace dans leur historique ; la création directe n'est jamais bloquée.
- Une inscription acceptée (offre faite) compte parmi les places en attente du suivi des capacités.

## US-07 (suite) · Prospection de groupe — implémentée

**En tant que** responsable des admissions, **je veux** enregistrer et suivre en une fois les prospects d'un groupe
(classe en visite, association, entreprise), **afin de** ne pas ressaisir chaque famille et d'agir après une journée de
visite.

**Critères d'acceptation**

- Un groupe porte organisation, cohorte, source, campagne, date de visite, effectif attendu, coordinateur et
  responsable ; sa fiche liste ses membres, le compteur membres / attendus, les membres ouverts par étape et les membres
  sans consentement.
- Saisie en lot : une personne par ligne (nom ; prénom ; e-mail ; téléphone), 200 lignes au plus ; cohorte, source,
  campagne, date de demande et responsable hérités du groupe ; doublon (même cohorte, e-mail et nom) ignoré et compté ;
  ligne invalide signalée avec son numéro sans bloquer les autres.
- Le premier membre passe un groupe nouveau à actif ; « confirmé » se pose à la main et seulement si le groupe a des
  membres.
- Faire avancer : tous les membres ouverts passent à l'étape choisie ; ceux déjà à cette étape ou au-delà sont laissés ;
  à partir de la candidature, ceux sans genre ou sans date de naissance sont laissés et nommés.
- Clore le groupe : « annulé » (membres clos avec le motif « programme annulé ») ou « perdu » (motif obligatoire) ; tous
  les membres ouverts sont clos comme perdus, tout ou rien ; un groupe clos est en lecture seule et ne se rouvre pas.
- Les activités de groupe (appel, invitation, visite collective) se consignent sur la fiche du groupe.
- Le consentement et la conversion en élève restent individuels ; un groupe qui a des prospects ne peut pas être
  supprimé.

## US-A01 · Ouverture et clôture d'année scolaire — P0

**En tant que** directeur, **je veux** ouvrir l'année N+1 à partir de l'année en cours et la clôturer avec des
contrôles, **afin de** préparer la rentrée sans ressaisie et d'archiver proprement l'année écoulée.

*Situation actuelle :* l'année a un statut (PLANNED / ACTIVE / CLOSED) mais aucun assistant ni contrôle.

**Critères d'acceptation**

- Un assistant d'ouverture recopie, au choix, niveaux, classes, périodes, règlements et capacités vers la nouvelle
  année ; les dates sont décalées et modifiables.
- La recopie affiche un récapitulatif (éléments copiés / ignorés) avant validation et ne modifie pas l'année source.
- La clôture est refusée tant qu'il reste des inscriptions ouvertes, des impayés ou des absences non justifiées ; la
  liste bloquante est affichée avec un lien vers chaque dossier.
- Un seul exercice peut être ACTIVE par tenant ; le changement de statut est historisé (qui, quand).
- Une année clôturée est en lecture seule ; seul un rôle ADMIN peut la rouvrir, avec motif.

## US-A02 · Réinscription et passage de classe en masse — P0

**En tant que** responsable administratif, **je veux** lancer une campagne de réinscription et appliquer les décisions
de
passage en lot, **afin de** constituer les classes de la rentrée sans traiter chaque élève à la main.

*Situation actuelle :* le changement de statut en masse existe ; la création d'une inscription N+1 et la décision de
passage ne sont pas gérées.

**Critères d'acceptation**

- Création en lot des inscriptions N+1 pour les élèves ACTIVE ou COMPLETED, au statut PROMISE (intention famille à
  recueillir).
- Chaque famille peut confirmer ou décliner ; les non-réponses sont relancées avant une échéance et passent en EXPIRED à
  son terme.
- Décision par élève : passage, redoublement, orientation ou départ, avec motif ; le redoublement renseigne l'indicateur
  correspondant de l'inscription.
- Affectation en lot aux classes de la rentrée, avec alerte si la capacité de la classe ou du niveau est atteinte ou
  inconnue.
- Un rapport de fin d'opération indique les élèves traités, ignorés et en erreur ; l'opération est tracée au journal d'
  audit.

## US-A03 · Frais de scolarité et facturation des familles — P0

**En tant que** gestionnaire administratif, **je veux** définir les frais, échéanciers et factures, **afin de** suivre
ce que chaque famille doit et a payé.

*Situation actuelle :* seuls des paiements d'inscription (montant, date, mode, référence) existent ; pas de grille,
d'échéancier,
de facture ni de solde. La cantine a ses propres écritures, non consolidées.

**Critères d'acceptation**

- Grille de frais par année, niveau et section (inscription, scolarité, options), dans la devise de l'établissement.
- Échéancier par inscription (dates et montants) généré depuis la grille et modifiable avec motif.
- Remises applicables : fratrie, bourse (référence de bourse du dossier élève), exception accordée par la direction.
- Facture ou reçu numéroté pour chaque échéance et chaque paiement ; un paiement s'impute à une ou plusieurs échéances.
- Solde par famille, facturé au parent désigné comme responsable financier du lien parent-élève.
- Liste des impayés avec ancienneté et relance (rappel manuel ou message) ; la clôture d'année et la réinscription
  tiennent compte du solde.
- Le rapprochement avec le budget (recettes) s'appuie sur ces écritures ; l'intégration comptable reste hors périmètre.

## US-A04 · Pièces obligatoires du dossier — P0

**En tant que** secrétaire d'admission, **je veux** une liste de pièces attendues par niveau et un contrôle de
complétude,
**afin de** ne confirmer que des dossiers complets.

*Situation actuelle :* pièces jointes libres ; le motif DOCUMENTS_MISSING existe mais n'est relié à aucun contrôle.

**Critères d'acceptation**

- La direction définit, par niveau ou section, les pièces obligatoires (acte de naissance, vaccinations, photo,
  justificatif de domicile, attestation d'assurance…).
- Chaque pièce porte un statut : à fournir, reçue, validée, refusée, expirée, avec date d'expiration le cas échéant.
- Le passage d'une inscription à CONFIRMED est refusé tant que les pièces obligatoires ne sont pas validées, sauf
  dérogation tracée (motif et auteur).
- Un tableau de bord liste les dossiers incomplets par classe ; une relance peut être envoyée aux familles concernées.
- Les pièces de santé ne sont visibles que des rôles habilités.

## US-A05 · Droits RGPD et exécution de la purge — P0

**En tant que** référent conformité, **je veux** traiter les demandes des personnes concernées et exécuter la purge des
données,
**afin de** respecter les obligations légales et les durées de conservation.

*Situation actuelle :* des politiques de rétention (catégorie, durée, purge automatique) sont paramétrables ; le
consentement
n'est géré que pour les prospects d'admission.

**Critères d'acceptation**

- Registre des demandes d'accès, de rectification et d'effacement : demandeur, date de réception, échéance légale,
  statut, décision motivée.
- Une demande d'accès produit un export des données de la personne ; une demande d'effacement anonymise ou supprime
  selon la politique de rétention et signale les données à conserver légalement.
- Consentements des familles par finalité (droit à l'image, sorties, communications) avec date, source et révocation ;
  la révocation est immédiatement prise en compte.
- Une purge ne s'exécute qu'après prévisualisation du volume concerné et validation par un rôle autorisé ; un journal
  conserve la politique appliquée, la date et le nombre d'enregistrements.
- Les exports et les accès aux données sensibles sont tracés au journal d'audit.

## US-A06 · Documents administratifs délivrés — P1

**En tant que** secrétaire, **je veux** générer les documents officiels d'un élève, **afin de** répondre aux demandes
des familles et des autres établissements.

*Situation actuelle :* seul le dossier élève s'exporte en PDF.

**Critères d'acceptation**

- Modèles disponibles : certificat de scolarité, attestation d'inscription, attestation de radiation, certificat de
  transfert, relevé d'assiduité.
- Chaque document est numéroté, daté, associé à son demandeur et archivé au dossier de l'élève.
- Le modèle utilise les données de l'établissement (en-tête, signataire) et celles du dossier ; un champ manquant bloque
  la génération avec message explicite.
- Un transfert (TRANSFERRED) propose automatiquement le certificat de transfert.
- Les documents émis restent consultables et ne sont pas modifiables ; une correction produit un nouveau document.

## US-A07 · Vue famille, doublons et import en lot — P1

**En tant que** responsable administratif, **je veux** voir un foyer dans son ensemble et importer des listes, **afin de
** limiter les erreurs de saisie.

*Situation actuelle :* les liens parent-élève portent les responsabilités ; pas de vue foyer, de détection de doublons
ni d'import.

**Critères d'acceptation**

- Vue famille : tous les enfants d'un parent, contacts, responsable financier, solde et inscriptions en cours.
- À la création d'un élève ou d'un parent, les doublons probables (nom, date de naissance, e-mail) sont signalés avant
  enregistrement.
- Fusion de deux dossiers : choix des valeurs retenues, report des liens, inscriptions et pièces jointes, historique de
  fusion conservé.
- Import CSV d'élèves, parents et personnel avec modèle téléchargeable, prévisualisation et rapport d'erreurs ligne par
  ligne ; rien n'est enregistré si l'utilisateur annule.

## US-A08 · Personnes autorisées et consignes d'urgence — P1

**En tant que** responsable de la vie scolaire, **je veux** connaître les personnes autorisées à récupérer un élève et
les restrictions en vigueur,
**afin de** garantir sa sécurité à la sortie et dans le transport.

*Situation actuelle :* aucune liste de personnes autorisées ; pas de consigne affichée hors liens parents.

**Critères d'acceptation**

- Par élève : personnes autorisées (nom, lien, téléphone, pièce d'identité à présenter) et personnes interdites avec
  référence du jugement.
- Garde alternée : jours ou semaines par responsable.
- Une consigne active est visible dans la vie scolaire, les absences/retards et l'affectation de transport de l'élève.
- Toute modification est historisée ; l'accès est limité aux rôles habilités.

## US-A09 · Congés du personnel et remplacements — P1

**En tant que** manager, **je veux** valider les demandes de congé et organiser les remplacements, **afin de** garantir
la continuité des cours.

*Situation actuelle :* statut de congé et solde de jours sur la fiche personnel ; remplacements d'emploi du temps gérés
séparément, sans lien avec une absence.

**Critères d'acceptation**

- Le membre du personnel (ou l'administration pour lui) crée une demande : type, dates, justificatif ; le manager
  désigné valide ou refuse avec motif.
- À l'approbation, le solde de congés est décompté et les cours concernés sont listés.
- Pour chaque cours impacté, des remplaçants disponibles (planning, qualifications, charge) sont proposés ; le choix
  crée la demande de remplacement existante.
- Un calendrier d'équipe affiche les absences approuvées par service et par site.
- Les motifs médicaux ne sont visibles que des rôles habilités.

## US-A10 · Échéances de contrat et cycle de vie du personnel — P1

**En tant que** responsable des ressources humaines, **je veux** être alerté des échéances et suivre l'arrivée et le
départ du personnel, **afin de** ne manquer aucune obligation.

*Situation actuelle :* dates de contrat, fin d'essai et certifications enregistrées, sans alerte ni parcours.

**Critères d'acceptation**

- Alertes configurables avant : fin de période d'essai, fin de CDD, expiration de certification ou de titre de séjour.
- Les alertes apparaissent dans le brief quotidien avec responsable et échéance.
- Liste de contrôle d'arrivée (dossier, accès, matériel remis) et de départ (restitution, clôture des accès, solde de
  congés) avec statut par tâche.
- Un départ propose de réaffecter les classes, services et créneaux de l'intéressé.

## US-A11 · Bulletins et décisions de conseil de classe — P1

**En tant que** directeur des études, **je veux** verrouiller les notes d'une période, produire les bulletins et
enregistrer les décisions du conseil, **afin de** les diffuser aux familles.

*Situation actuelle :* politique de notation et résultats d'évaluation existent ; les conseils de classe sont des
événements de calendrier sans avis par élève.

**Critères d'acceptation**

- Une période peut être verrouillée : après verrouillage, une note ne se modifie qu'avec motif et validation.
- Génération des bulletins par classe selon la politique de notation en vigueur ; une note manquante est signalée,
  jamais assimilée à zéro.
- Saisie par élève de l'avis du conseil (félicitations, encouragements, mise en garde, passage, redoublement) rattaché à
  l'événement du conseil.
- Diffusion aux familles après validation de la direction ; la lecture est suivie lorsque le canal le permet.

## US-A12 · Rôles, délégation et droits par site — P1

**En tant que** directeur, **je veux** connaître et ajuster les droits de chaque rôle, **afin de** déléguer sans perdre
le contrôle.

*Situation actuelle :* rôles DIRECTOR, ADMIN, ADMISSIONS, COMMUNICATION ; la propagation des rôles dans l'environnement
reste à valider.

**Critères d'acceptation**

- Une matrice rôles/écrans/actions est consultable et exportable.
- Délégation temporaire de droits à un autre utilisateur, avec dates de début et de fin et retrait automatique.
- Périmètre par site : un utilisateur ne voit que les élèves, classes et salles de ses sites.
- Les délégations et changements de droits sont tracés au journal d'audit.

## US-A13 · Examens et orientation — P2

**En tant que** responsable pédagogique, **je veux** gérer les inscriptions aux examens et les vœux d'orientation, *
*afin de** accompagner les élèves jusqu'au diplôme.

**Critères d'acceptation**

- Session d'examen avec calendrier, salles, surveillants et élèves inscrits ; convocations envoyées aux familles.
- Saisie des résultats officiels et édition des relevés ou diplômes.
- Vœux d'orientation par élève, avis du conseil et décision finale ; le passage en ALUMNI est proposé après diplôme.

## US-A14 · Inventaire et prêt de matériel — P2

**En tant que** gestionnaire, **je veux** suivre les prêts et l'inventaire, **afin de** éviter les pertes et préparer le
budget.

**Critères d'acceptation**

- Prêt et retour d'une ressource à un élève ou à un membre du personnel, avec date de retour attendue et relance.
- Inventaire annuel avec écart entre stock théorique et constaté.
- Panne ou maintenance signalée sur une ressource ou une salle et suivie jusqu'à résolution.

## US-A15 · Registre des visiteurs — P2

**En tant qu'** agent d'accueil, **je veux** enregistrer les visiteurs et les sorties exceptionnelles d'élèves, **afin
de** assurer la sécurité du site.

**Critères d'acceptation**

- Enregistrement d'un visiteur : identité, motif, personne visitée, heures d'entrée et de sortie, site.
- Sortie exceptionnelle d'un élève : demandeur autorisé (voir US-A08), heure, motif ; l'absence correspondante est
  justifiée automatiquement.
- Un visiteur encore présent après fermeture est signalé ; les données sont purgées selon la politique de rétention.
