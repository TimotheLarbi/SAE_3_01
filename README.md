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
   - [Compilation et lancement manuels](#compilation-et-lancement-manuels)
5. [Utiliser l'application](#utiliser-lapplication)
6. [Format des fichiers XML](#format-des-fichiers-xml)
7. [Limitations connues](#limitations-connues)

---

## Fonctionnalités

- Ouverture, modification et enregistrement de diagrammes de classes au format XML
- Affichage UML : classes (nom, stéréotype, `{abstract}`), attributs et méthodes avec visibilité (`+ - # ~`), membres statiques soulignés, attributs `{gelé}` (final)
- Liens entre classes : association, héritage, implémentation (avec sens, multiplicités, rôles et classe d'association)
- Édition directe : déplacement des classes, ajout / suppression de classes, d'attributs, de méthodes et de liens
- Explorateur arborescent du diagramme
- Annulation des dernières actions (`Ctrl+Z`)
- Zoom et déplacement dans le diagramme
- Export du diagramme en PDF
- Contrôle de la saisie (noms, types, multiplicités, rôles) avec messages d'erreur

---

## Prérequis

| Élément | Version |
|---|---|
| **JDK** (pas seulement le JRE : `javac` est nécessaire) | **17 ou plus** |
| Bibliothèques | Fournies dans `lib/` : `jdom-2.0.6.jar` (lecture/écriture XML) et `openpdf-1.3.43.jar` (export PDF) |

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
├── metier/            Modèle (Classe, Lien, Diagramme, LecteurXML, Pile d'annulation, Verification…)
├── data/              Exemples de diagrammes + diagramme.dtd
├── images/            Icônes de la barre d'outils
├── lib/               Bibliothèques .jar (JDOM, OpenPDF)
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
| **Explorateur du diagramme** (gauche) | Arbre des classes avec leurs attributs et méthodes. Cliquer sur une ligne sélectionne la classe. Boutons **Ajouter**, **Supprimer**, **Actualiser**. |
| **Zone de dessin** (centre) | Le diagramme UML. |
| **Barre d'outils « Outils »** (bas) | Choix du mode d'interaction (déplacement, sélection multiple, lien), suppression. |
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
| Flèches | **Déplacement** (par défaut) | Cliquer-glisser une classe pour la déplacer ; cliquer-glisser le fond pour déplacer la vue ; cliquer une classe ou un lien pour le sélectionner |
| Sélection | **Sélection multiple** | *Pas encore implémenté* |
| Lien | **Relier** | Cliquer la classe **source**, puis la classe **cible** : un lien d'association est créé (à modifier ensuite dans le panneau de droite) |
| Corbeille | **Supprimer** | Supprime la classe ou le lien actuellement sélectionné |

### Ajouter, modifier, supprimer

**Classes**
- **Ajouter** (explorateur, à gauche) crée une classe `NouvelleClasse1`, `NouvelleClasse2`… en haut à gauche du diagramme ; déplacez-la ensuite à la souris.
- Sélectionnez une classe : le panneau de droite permet de changer son **nom** (validation avec `Entrée`).
- **Supprimer** (explorateur ou icône corbeille) supprime la classe sélectionnée **et les liens qui y sont rattachés**.

**Attributs et méthodes** (panneau de droite, classe sélectionnée)
- **Ajouter un attribut** / **Ajouter une méthode** créent un membre par défaut à renommer.
- Chaque champ (nom, type, type de retour, paramètres) se valide avec **`Entrée`**.
- Un paramètre s'écrit `nom : type`.
- **Cacher / Afficher** masque ou réaffiche le membre dans le diagramme (une ligne `...` indique qu'il y a des éléments masqués).
- **Supprimer** retire le membre.

**Liens** (cliquez sur le trait d'un lien pour le sélectionner)

Le panneau de droite permet de régler :
- le **type** : `ASSOCIATION`, `HERITAGE` ou `IMPLEMENTATION` (trait pointillé) ;
- le **sens** : aucun, source → cible, cible → source, double ;
- la **multiplicité** et le **rôle** de chaque extrémité ;
- la **classe d'association** (optionnelle).

**Règles de saisie** (une boîte de dialogue explique l'erreur le cas échéant) :
- noms de classes, attributs, méthodes, rôles : identifiants Java (lettres, chiffres, `_`, `$`, sans espace, sans commencer par un chiffre) ;
- noms de classes uniques dans le diagramme ;
- multiplicités de la forme `1`, `*`, `0..1`, `1..*`, `2..5` (jamais `0` ni `0..0`).

### Annuler

`Édition → Annuler` (`Ctrl+Z`) annule les dernières actions : ajout/suppression de classes, attributs, méthodes et liens, déplacements, renommages.

### Enregistrer et exporter

| Action | Menu | Raccourci |
|---|---|---|
| Ouvrir un diagramme XML | Fichier → Ouvrir un fichier… | `Ctrl+O` |
| Enregistrer | Fichier → Enregistrer | `Ctrl+S` |
| Enregistrer sous… | Fichier → Enregistrer sous… | `Ctrl+Maj+S` |
| Exporter en PDF | Fichier → Exporter sous format PDF | `Ctrl+E` |
| Quitter | Fichier → Quitter | `Ctrl+Q` |

- L'export PDF produit une page unique, ajustée à la taille du diagramme (le diagramme ne doit pas être vide).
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
| `Ctrl+C` | Centrer la vue |
| `Ctrl+Q` | Quitter |

---

## Format des fichiers XML

Les diagrammes sont validés par **`data/diagramme.dtd`**. Chaque fichier doit commencer par :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE diagramme SYSTEM "diagramme.dtd">
```

> Le chemin `diagramme.dtd` est **relatif au fichier XML** : placez vos diagrammes dans le dossier `data/` (ou copiez `diagramme.dtd` à côté de votre fichier), sinon l'ouverture échouera.
> Par défaut, **Enregistrer sous…** propose le dossier courant : pensez à choisir `data/`.

Exemple minimal :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE diagramme SYSTEM "diagramme.dtd">
<diagramme nom="Mon diagramme">
  <classe id="Animal" nom="Animal" abstraite="true" x="80" y="80">
    <attribut nom="nom" type="String" visibilite="private" />
    <methode nom="crier" typeRetour="void" visibilite="public" abstraite="true" />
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
| `attribut`, `methode` | `visibilite` | `public`, `private`, `protege`, `package` |
| `lien` | `type` | `association`, `heritage`, `implementation` |
| `lien` | `sens` | `aucun`, `source_vers_cible`, `cible_vers_source`, `double` |

Le dossier `data/` contient deux diagrammes d'exemple : `test_affichage_complet.xml` (bibliothèque) et `stressTest.xml` (diagramme volumineux).

---

## Limitations connues

Fonctionnalités visibles dans l'interface mais **pas encore branchées** dans cette version :

- Menu **Fichier → Nouveau Fichier**
- **Édition → Refaire** et le bouton « refaire » de la barre d'outils
- Menu **Aide → Documentation**
- Mode **Sélection multiple**
- Les boutons « annuler » et « ajouter » de la barre d'outils (utilisez `Ctrl+Z` et le bouton **Ajouter** de l'explorateur)
