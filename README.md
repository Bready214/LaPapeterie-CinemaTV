<div align="center">

# 🎬 La Papeterie — CinemaTV

**Construisez votre cinéma ou votre boîte de nuit : écrans, navigateur, DJ, sonorisation, éclairages, effets et microphone.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.18.2-6C5CE7)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Prise en main](#-prise-en-main)
- [Commandes et configuration](#-commandes-et-configuration)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

### 📺 Écrans, TV et médias
- **SmartScreen** (écrans de cinéma et télévisions, multi-blocs) avec **OS intégré, applis et navigateur web** Chromium (via MCEF) : télécommande, réglages d'image et de son, sortie audio vers les enceintes.
- **Screen (vidéo DJ)** : écran vidéo pouvant afficher le flux vidéo lié à une platine DJ.
- **Médiathèque du monde** : import et partage d'images, de vidéos et de fichiers audio compatibles (stockés dans `cinematv_media` dans le dossier du monde).
- **Radio** et choix des sons diffusés par les enceintes.
- Seul le son des écrans CinemaTV passe par les enceintes : le son des navigateurs des autres mods (téléphone MinePhone, YouTube…) n'est ni capturé ni coupé.
- Le son du club (enceintes, tables DJ, écrans) peut être enregistré dans les vidéos de MinePhone.
- Réglages de performance côté client pour les navigateurs et leur distance de chargement.

### 🎧 Son, platine DJ et microphone
- **Platine DJ** à deux platines : crossfader, faders, potards (égaliseur, filtres), pads d'effets lumineux, BPM réglable (TAP, molette).
- **Boucles (loop)** sur chaque platine : LOOP IN, boucle de 1/4 à 32 temps (÷2 / ×2 ou molette), activation/coupure en direct ; état synchronisé par le serveur, son entendu par tous les joueurs.
- **Enceintes**, **line arrays** et **retours de scène**, avec zones sonores et **outil son** pour le réglage audio.
- **Micro à main**, **pied de micro** et **micro oreillette** (porté sur la tête), reliables à la table DJ (accroupi + clic droit sur la table).
- Réglages du micro : égaliseur, écho, réverbération et autotune.
- L'intégration de la voix au chat vocal nécessite **Simple Voice Chat**.

### 💡 Éclairage et effets de scène
- **Projecteurs de scène**, **lyres motorisées**, **projecteurs laser** (éditeur de programmes laser), **laser plafond**, **derby**, **stroboscopes**, **boule à facettes** et **canon UV (lumière noire)**.
- **Dalles LED de piste** : dalles noires éteintes, seules les cases allumées brillent.
- Effets : **machine à fumée**, **machine à flammes**, **fontaine pyrotechnique**, **jet de CO₂**, **canon à confettis**.
- **Treillis alu** et **jonctions de treillis** pour accrocher l'éclairage.
- **Outil de réglage** pour nommer et configurer chaque appareil.

### 🏗️ Décor et construction
- Cinéma : **fauteuils de cinéma** (on peut s'asseoir).
- Boîte de nuit : **canapés VIP** (avec accoudoir), **table VIP** en verre fumé noir poli, **tabourets de bar**, **enseignes néon** (BAR, logo, tube néon) au texte personnalisable.
- Construction : **béton ciré** et sa dalle, **panneaux à lattes** (clair, foncé), **vitre miroir**, **gaine de ventilation**.
- Sanitaires : **toilettes**, **urinoir**, **lavabo**.
- **Caméras de surveillance** et **moniteurs** pour afficher leur image.
- **Ordinateur de gestion** : applis BAR (prix) et BILLETTERIE (réglages), interface soignée.

### 🍸 Bar et boissons
- **Comptoir de bar** qui se raccorde tout seul en coin intérieur ou extérieur, comme un escalier.
- Décor de bar : seau à champagne, tireuse à bière, pyramide de champagne, casier à vin, bouteilles de spiritueux, cocktails.
- **12 bouteilles** fabricables en survie : vodka, whisky, rhum, pastis, bière, champagne, jus d'orange, jus de pomme, cola, soda à l'orange, limonade, sirop de grenadine. Avec **Croptopia**, ses fruits et céréales servent aux recettes ; sinon, des ingrédients vanilla.
- **Verres** (3 vitres → 4 verres) et **flûte à champagne**, en 3D : verre transparent, boisson (couleur et hauteur) qui suit le contenu réel, en main comme dans l'inventaire.
- Verres et bouteilles à poser sur **n'importe quel bloc**, un par coin, **4 maximum par bloc** ; sur une table VIP, sur le plateau. Clic droit sur un verre posé = le reprendre ; on boit en main.
- Bouteille + clic droit sur un verre = une dose (4 max, mélanges possibles). **Toutes les bouteilles se boivent au goulot** (clic droit maintenu).
- **Étagère à bouteilles** et **étagère à verres** : 5 emplacements en haut, 5 en bas, objets visibles ; objet en main + clic droit = ranger, main vide = reprendre.
- **Commande au barman** à la **caisse enregistreuse de La Papeterie - Économie** (option « Boîte de nuit », bouton « Prix du bar… ») : verre ou bouteille payé en **espèces ou par carte**, recette versée au gérant. Un alcool fort se commande pur (2 doses) ou allongé (1 dose + 3 de diluant), au même prix.

### 🥴 Ivresse et envie pressante
- **Ivresse selon le degré** de chaque alcool (vodka/whisky/rhum 40°, pastis 45°, champagne 12°, bière 5°) et de la quantité réellement bue ; le taux baisse d'une unité toutes les 2 minutes.
- Effets : caméra qui tangue et marche en zigzag, réglables dans `config/cinematv-common.toml` (activables séparément, intensités, fréquence, durée, progression).
- **Envie pressante** : chaque boisson remplit la vessie (jauge à côté des cœurs). Pleine, elle inflige de légers dégâts jusqu'au passage aux **toilettes** (clic droit ; accroupi = simplement s'asseoir) ou à l'**urinoir**.

### 🧍 Personnel (PNJ)
- **Barman** (clic droit = commander à la caisse la plus proche) et **danseuses** qui se promènent et dansent aux **barres de pole dance** (empilables, socle lumineux) avec une emote Emotecraft du dossier `emotes/`.
- Tenue, nom, danse, zone et rythme réglables avec l'outil de réglage.
- Avec **La Papeterie - PersoManager** : vrai personnage (visage généré, coiffure 3D, silhouette homme ou femme), éditeur via **Outil de réglage → « Personnaliser l'apparence… »** (bouton « Nouveau visage aléatoire »), et vêtements PersoManager acceptés (clic droit avec un vêtement). Sans PersoManager, rien ne change.

### 🎟️ Billetterie
- **Distributeur de tickets** : ticket journée, ticket semaine et **abonnement mensuel** prélevé automatiquement sur le compte bancaire (résiliable : accroupi + clic droit sur la carte). Paiement en espèces ou par carte.
- Réglages dans l'ordinateur de gestion (appli BILLETTERIE) : nom de l'entreprise, prix et durée de validité de chaque formule.
- Tickets datés avec le **calendrier du monde** de MinePhone.
- **Scanner d'entrée** : ticket ou abonnement valide = **signal redstone** de 3 s (portes, portillons…).

## 📦 Installation

### Prérequis

| Composant | Requis ? | Détail |
|---|---|---|
| Minecraft | Oui | 1.20.1 |
| Minecraft Forge | Oui | 47.x |
| [MCEF](https://www.curseforge.com/minecraft/mc-mods/mcef) | **Oui, côté client** | Fournit Chromium pour les écrans avec navigateur; version compatible Forge 1.20.1 requise. |
| [Simple Voice Chat](https://modrepo.de/minecraft/voicechat/overview) | Non | Optionnel; nécessaire aux fonctions de voix du micro. À installer côté client et serveur pour le vocal multijoueur. |

### Étapes

1. Installez Minecraft 1.20.1 avec Forge 47.x.
2. Téléchargez [`lapapeterie_cinematv-1.18.2.jar`](../../releases/latest) depuis les [Releases](../../releases).
3. Installez CinemaTV côté client et côté serveur en multijoueur.
4. Installez **MCEF sur chaque client** : il est nécessaire au navigateur intégré.
5. (Facultatif) Installez Simple Voice Chat côté client et serveur pour utiliser les fonctions vocales du microphone.
6. Démarrez le jeu; les blocs et objets du mod sont disponibles dans son onglet créatif.

## 🎮 Prise en main

- **Écrans** : placez un écran et interagissez avec lui pour accéder à son interface et à ses fonctions.
- **Médiathèque** : utilisez l’interface prévue en jeu pour consulter et importer les médias du monde. Les fichiers sont stockés dans `cinematv_media` dans le dossier du monde. Respectez les limites indiquées par le jeu.
- **Platine DJ et effets** : placez les appareils de son et d’éclairage, puis utilisez les interfaces et outils du mod pour les configurer.
- **Microphone** : maintenez le clic droit pour parler dans le micro. Le micro oreillette se porte sur la tête. Pour relier un microphone compatible à une table DJ, accroupissez-vous et faites clic droit sur la table.
- **Objets liés** : les infobulles en jeu indiquent les actions et l’état de liaison disponibles.

## 💬 Commandes et configuration

Le mod n'ajoute aucune commande : tout se règle dans les interfaces des écrans et des appareils.

CinemaTV propose une configuration **client** dans `config/cinematv-client.toml`, section `[performance]` :

| Option | Défaut | Description |
|---|---:|---|
| `maxBrowsers` | 3 | Nombre maximal de navigateurs d’écran actifs simultanément (1–16). |
| `loadDistance` | 48 blocs | Distance de chargement du navigateur (8–256). |
| `resolution` | 1280 px | Largeur de rendu du navigateur (320–3840). |
| `hearingDistance` | 32 blocs | Distance d’écoute audio des écrans (4–256). |
| `unloadSeconds` | 30 s | Délai avant de fermer un navigateur inutilisé (2–600). |

MCEF et Simple Voice Chat possèdent leurs propres réglages indépendants.

### 🖼️ Qualité des textures

> **Réaliste** : toutes les textures sont redessinées de zéro en 512 px : matières et appareils (cuir capitonné, velours, chrome, LED, platine DJ, écrans…), bouteilles avec étiquettes, verres, barmans et danseuses (skins), tickets, outils. Dans `lapapeterie_quality/realistic/`.

Les textures sont en **64x64 par défaut** (qualité Moyenne). Avec [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite), chaque joueur choisit la qualité de ce mod : très basse (16x16), basse (32x32), moyenne (64x64), haute (128x128), très haute (256x256) ou ultra (512x512).
Les textures d'origine sont gardées dans `src/main/resources/lapapeterie_quality/very_low/` (16x16) et `low/` (32x32) ; une texture faite à la main pour un niveau se range dans `lapapeterie_quality/<niveau>/assets/...`. Les autres niveaux sont générés par La Papeterie - Qualité.
Pour repasser une texture ajoutée en 64x64 : `java tools/Upscale64.java .` (l'original est sauvegardé automatiquement dans le bon niveau).

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le JAR est généré dans `build/libs/`.

## 🧩 La suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [La Papeterie - ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Portage 1.20.1 d'ArchitectureCraft : toits, colonnes, arches, fenêtres, escaliers… |
| [La Papeterie - Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [La Papeterie - CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans de cinéma et télévisions avec un OS intégré et un navigateur web. |
| [La Papeterie - ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Citoyens MineColonies vivants : discussions par IA, mémoire, affinité. |
| [La Papeterie - EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Masque les lignes de debug d'Earth Platform quand l'écran F3 est fermé. |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires avec code, distributeurs. |
| [La Papeterie - Electricity](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Électricité réaliste : volts, ampères, câbles, générateurs, batteries et machines. |
| [La Papeterie - EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [La Papeterie - FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Portage 1.20.1 de FlenixRoads : routes à hauteur variable, peintures au sol, trottoirs. |
| [La Papeterie - MalisisDoors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de MalisisDoors : portes animées et coulissantes, rideaux, digicode… |
| [La Papeterie - MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphones fonctionnels : carte SIM, appels, messages, photos, store d'applications, MineChats. |
| [La Papeterie - MTR](https://github.com/Yahiito/LaPapeterie-MTR) | Yahiito | Addon Minecraft Transit Railway : rails tout droit et rapides, styles de voie, rames, écrans et annonces de gare. |
| [La Papeterie - NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [La Papeterie - PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage (taille, carrure, tête, couleur, nom RP). |
| [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite) | Yahiito | Un seul écran pour choisir la qualité des textures de chaque mod, de 16x16 à 512x512. |
| [La Papeterie - Temps](https://github.com/Yahiito/LaPapeterie-Temps) | Yahiito | Durée des journées réglable, soleil qui se couche plus tard l'été, calendrier du monde commun aux mods. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Mod développé par **Bready** pour la suite La Papeterie.

Tous droits réservés. Les dépendances tierces (MCEF, Simple Voice Chat) sont distribuées sous leurs propres licences.
