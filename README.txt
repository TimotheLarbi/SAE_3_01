# FrameUML — SAE 3.01

Application de bureau en **Java (Swing)** pour **visualiser et éditer des diagrammes de classes UML**.
Les diagrammes sont stockés au format **XML** (validé par une DTD) et peuvent être exportés en **PDF**.

---

## Sommaire

1. [Fonctionnalités](#fonctionnalités)
2. [Prérequis](#prérequis)
3. [Structure du projet](#structure-du-projet)
4. [Lancer l'application](#lancer-lapplication)
   - [Windows](#windows)
   - [Linux / macOS](#linux--macos)
5. [Utiliser l'application](#utiliser-lapplication)
6. [Format des fichiers XML](#format-des-fichiers-xml)

---

## Fonctionnalités

- Ouverture, modification et enregistrement de diagrammes de classes au format XML
- Affichage UML : classes (nom, stéréotype, `{abstract}`, `{gelé}`, `{feuille}`), attributs et méthodes avec visibilité (`+ - # ~`), membres statiques soulignés, membres `{gelé}` (final), méthodes `{abstract}` et `{feuille}`
- Liens entre classes : association, héritage, implémentation (avec sens, multiplicités, rôles et classe-association)
- Édition directe : déplacement des classes, ajout / suppression de classes, d'attributs, de méthodes et de liens
- Sélection de plusieurs classes (`Ctrl+clic` ou rectangle de sélection) et déplacement en groupe
- Masquer / afficher les attributs, les méthodes ou les liens d'une classe, ou chaque attribut et chaque méthode un par un
- Explorateur arborescent du diagramme
- Annuler et refaire les dernières actions (`Ctrl+Z`, `Ctrl+Maj+Z`)
- Zoom et déplacement dans le diagramme
- Export du diagramme en PDF (écrit en Java, sans bibliothèque externe)
- Contrôle de la saisie (noms, types, multiplicités, rôles) avec messages d'erreur

---

## Prérequis

| Élément | Version |
|---|---|
| **JDK** (pas seulement le JRE : `javac` est nécessaire) | **17 ou plus** |
| Bibliothèque | Fournie dans `lib/` : `jdom-2.0.6.jar` (lecture/écriture XML). L'export PDF n'utilise aucune bibliothèque externe |

Vérifier l'installation :

```bash
java -version
javac -version
```

## Structure du projet

```
SAE_3_01/
├── Controleur/        Controleur.java  (point d'entrée : main)
├── IHM/               Fenêtre et panneaux Swing
├── metier/            Modèle (Classe, Lien, Diagramme, LecteurXML, Pile d'annulation, Verification, ExportPDF…)
├── data/              Exemples de diagrammes + diagramme.dtd
├── images/            Icônes de la barre d'outils
├── lib/               Bibliothèque .jar (JDOM)
├── bin/               Fichiers compilés (générés)
├── Lanceur.bat        Compile et lance l'application (Windows)
└── Lanceur.sh         Compile et lance l'application (Linux / macOS)
```

---

## Lancer l'application

> L'application charge ses icônes (`./images`) et ouvre ses fichiers (`./data`) avec des **chemins relatifs**.
> Elle doit donc être lancée **depuis la racine du projet** (les lanceurs s'en chargent automatiquement).

### Windows

Double-cliquez sur **`Lanceur.bat`**
(ou, dans un terminal : `cd SAE_3_01` puis `Lanceur.bat`).

### Linux / macOS

```bash
cd SAE_3_01
chmod +x Lanceur.sh
./Lanceur.sh
```

## Utiliser l'application

### Prise en main rapide

1. Lancez l'application : une fenêtre **FrameUML** s'ouvre (au minimum 1100 × 700).
2. **Fichier → Ouvrir un fichier…** (`Ctrl+O`) et choisissez par exemple `data/test_affichage_complet.xml`.
3. Le diagramme s'affiche. Cliquez sur une classe pour la sélectionner et modifier ses détails à droite.
4. Enregistrez avec `Ctrl+S`.

### L'interface

| Zone | Rôle |
|---|---|
| **Explorateur du diagramme** (gauche) | Arbre des classes avec leurs attributs, méthodes et liens. Cliquer sur une ligne sélectionne la classe (`Ctrl+clic` pour en sélectionner plusieurs). Le bouton **Actualiser** (flèche circulaire) recharge le fichier depuis le disque. |
| **Zone de dessin** (centre) | Le diagramme UML. |
| **Barre d'outils « Outils »** (bas) | Choix du mode d'interaction (déplacement, sélection multiple, lien) et boutons d'action : ajouter une classe, supprimer, annuler, refaire. |
| **Panneau de modification** (droite) | Apparaît quand une classe ou un lien est sélectionné ; permet d'en éditer les propriétés. Redimensionnable. |

### Naviguer dans le diagramme

| Action | Résultat |
|---|---|
| **Molette de la souris** | Zoom avant / arrière (de 20 % à 500 %), centré sur le curseur |
| **Cliquer-glisser sur le fond** (mode déplacement) | Déplace la vue |
| **Affichage → Centrer** (`Ctrl+C`) | Remet la vue à sa position d'origine |

### Les modes de la barre d'outils

| Icône | Mode | Comportement |
|---|---|---|
| Flèches | **Déplacement** (par défaut) | Cliquer-glisser une classe pour la déplacer (si plusieurs classes sont sélectionnées, tout le groupe se déplace) ; cliquer-glisser le fond pour déplacer la vue ; cliquer une classe ou un lien pour le sélectionner ; `Ctrl+clic` sur une classe pour l'ajouter à la sélection ou la retirer |
| Sélection | **Sélection multiple** | Cliquer-glisser sur le fond trace un rectangle : toutes les classes touchées sont sélectionnées. Avec `Ctrl` enfoncé au départ, la sélection existante est conservée |
| Lien | **Relier** | Cliquer la classe **source**, puis la classe **cible** : un lien d'association est créé (à modifier ensuite dans le panneau de droite). Un message explique pourquoi si le lien est impossible |

Les autres boutons de la barre d'outils sont des actions immédiates :

| Icône | Action |
|---|---|
| **+** | Ajoute une nouvelle classe |
| Corbeille | Supprime la sélection (classes, ou lien) |
| Flèches arrondies | **Annuler** et **Refaire** |

### Ajouter, modifier, supprimer

**Classes**
- Le bouton **+** (barre d'outils) ou **Édition → Nouvelle classe** (`Ctrl+Maj+C`) crée une classe `NouvelleClasse1`, `NouvelleClasse2`… en haut à gauche du diagramme (position 0, 0) ; déplacez-la ensuite à la souris ou saisissez ses coordonnées **X** et **Y** dans le panneau de droite.
- Sélectionnez une classe : le panneau de droite permet de changer son **nom**, son **stéréotype**, ses **propriétés** (`abstract`, `gele`, `feuille`, séparées par une virgule) et sa position (validation avec `Entrée`).
- La corbeille ou **Édition → Supprimer la classe** (`Ctrl+Alt+C`) supprime la ou les classes sélectionnées **et les liens qui y sont rattachés**.

**Attributs et méthodes** (panneau de droite, classe sélectionnée)
- **Ajouter un attribut** / **Ajouter une méthode** créent un membre par défaut à renommer.
- Chaque champ (nom, type, type de retour, paramètres) se valide avec **`Entrée`**.
- Un paramètre s'écrit `nom : type`.
- **Cacher / Afficher** masque ou réaffiche le membre dans le diagramme (une ligne `...` indique qu'il y a des éléments masqués).
- **Supprimer** retire le membre.

**Masquer en une fois** (section « Affichage de la classe », en haut du panneau de droite)

Trois boutons **Attributs**, **Méthodes** et **Liens** s'appliquent uniquement à la classe sélectionnée. Un bouton enfoncé signifie « affiché » ; un clic masque tout, un second clic réaffiche tout.
- Masquer les attributs ou les méthodes est **enregistré dans le fichier XML** et s'annule en **un seul** `Ctrl+Z`.
- Masquer les liens ne change que l'affichage : ce n'est ni enregistré ni annulable, et les liens redeviennent visibles quand on ouvre ou actualise un fichier.

**Liens** (cliquez sur le trait d'un lien pour le sélectionner, ou sur son bouton dans la section « Liens » du panneau d'une classe)

Le panneau de droite permet de régler :
- le **type** : `ASSOCIATION`, `HERITAGE` ou `IMPLEMENTATION` (trait pointillé) ;
- le **sens** : aucun (association seulement), source → cible, cible → source, double ;
- la **multiplicité** et le **rôle** de chaque extrémité (association seulement) ;
- la **classe-association** (association seulement) : une classe existante, ou **(nouvelle classe)** pour en créer une.

La corbeille supprime le lien sélectionné.

**Règles de saisie** (une boîte de dialogue explique l'erreur le cas échéant) :
- noms de classes, attributs, méthodes, rôles : identifiants Java (lettres, chiffres, `_`, `$`, sans espace, sans commencer par un chiffre) ;
- noms de classes uniques dans le diagramme ;
- multiplicités de la forme `1`, `*`, `0..1`, `1..*`, `2..5` (jamais `0` ni `0..0`).

### Annuler et refaire

`Édition → Annuler` (`Ctrl+Z`) annule les dernières actions, `Édition → Refaire` (`Ctrl+Maj+Z`) les rétablit. Les boutons de la barre d'outils font la même chose.

Sont concernés : ajout/suppression de classes, attributs, méthodes et liens, déplacements (y compris de groupe), renommages et modifications, masquage/affichage des attributs et des méthodes. Faire une nouvelle action après un retour en arrière efface les actions à refaire. L'historique est limité à **100 actions**.

### Enregistrer et exporter

| Action | Menu | Raccourci |
|---|---|---|
| Ouvrir un diagramme XML | Fichier → Ouvrir un fichier… | `Ctrl+O` |
| Enregistrer | Fichier → Enregistrer | `Ctrl+S` |
| Enregistrer sous… | Fichier → Enregistrer sous… | `Ctrl+Maj+S` |
| Exporter en PDF | Fichier → Exporter sous format PDF | `Ctrl+E` |
| Quitter | Fichier → Quitter | `Ctrl+Q` |

- L'export PDF produit une page unique, ajustée à la taille du diagramme (le diagramme ne doit pas être vide). Le diagramme est dessiné dans une image (3 fois sa taille à l'écran, plafonnée à 5000 pixels), puis l'image est écrite pixel par pixel dans le PDF par la classe `ExportPDF`. La sélection n'est pas dessinée et les éléments masqués restent masqués. Pour un très grand diagramme, le texte est plus petit.
- **Actualiser** (explorateur) recharge le fichier depuis le disque.
- À la fermeture ou à l'actualisation, si le fichier a été modifié, l'application propose d'**enregistrer**, d'**annuler** ou de **ne pas enregistrer**.

### Tout récapituler : raccourcis clavier

| Raccourci | Action |
|---|---|
| `Ctrl+O` | Ouvrir |
| `Ctrl+S` | Enregistrer |
| `Ctrl+Maj+S` | Enregistrer sous |
| `Ctrl+E` | Exporter en PDF |
| `Ctrl+Z` | Annuler |
| `Ctrl+Maj+Z` | Refaire |
| `Ctrl+Maj+C` | Nouvelle classe |
| `Ctrl+Alt+C` | Supprimer la classe |
| `Ctrl+C` | Centrer la vue |
| `Ctrl+Q` | Quitter |
| `Ctrl+clic` | Ajouter / retirer une classe de la sélection (diagramme ou explorateur) |

---

## Format des fichiers XML

Les diagrammes sont validés par **`data/diagramme.dtd`**. Chaque fichier doit commencer par :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE diagramme SYSTEM "diagramme.dtd">
```

> Le chemin `diagramme.dtd` est **relatif au fichier XML** : placez vos diagrammes dans le dossier `data/` (ou copiez `diagramme.dtd` à côté de votre fichier), sinon l'ouverture échouera.
> Avec **Enregistrer sous…**, pensez à choisir le dossier `data/`.

Exemple minimal :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE diagramme SYSTEM "diagramme.dtd">
<diagramme nom="Mon diagramme">
  <classe id="Animal" nom="Animal" proprietes="abstract" x="80" y="80">
    <attribut nom="nom" type="String" visibilite="private" />
    <methode nom="crier" typeRetour="void" visibilite="public" proprietes="abstract" />
  </classe>
  <classe id="Chien" nom="Chien" x="80" y="300">
    <methode nom="Chien" visibilite="public">
      <parametre nom="nom" type="String" />
    </methode>
  </classe>
  <lien type="heritage" source="Chien" cible="Animal" />
</diagramme>
```

Valeurs possibles :

| Élément | Attribut | Valeurs |
|---|---|---|
| `classe` | `proprietes` | `abstract`, `gele`, `feuille` (séparées par une virgule ou un espace) |
| `classe` | `stereotype` | texte libre, par exemple `entity` |
| `classe` | `x`, `y` | position en pixels (si absents, la classe est placée automatiquement) |
| `classe` | `afficherAttributs`, `afficherMethodes` | `true` (par défaut) ou `false` |
| `attribut`, `methode` | `visibilite` | `public`, `private`, `protege`, `package` |
| `attribut`, `methode` | `portee` | `instance` (par défaut) ou `classe` (statique, souligné) |
| `attribut` | `proprietes` | `gele` |
| `methode` | `proprietes` | `abstract`, `gele`, `feuille` |
| `attribut`, `methode` | `affiche` | `true` (par défaut) ou `false` (masqué) |
| `lien` | `type` | `association`, `heritage`, `implementation` |
| `lien` | `sens` | `aucun`, `source_vers_cible`, `cible_vers_source`, `double` |
| `lien` | `multSource`, `multCible`, `roleSource`, `roleCible` | multiplicités et rôles aux extrémités |
| `lien` | `classeAssociation` | `id` d'une classe existante |

Le dossier `data/` contient plusieurs diagrammes d'exemple : `test_affichage_complet.xml` et `diagramme_1.xml` (bibliothèque, affichage complet), `test_sans_coordonnees.xml` (classes sans position), `stressTest.xml` (diagramme volumineux) et `UnBeauNomQuiVaAvec.xml` (nom de fichier très long).