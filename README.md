<div align="center">

# 🎬 La Papeterie — CinemaTV

**Construisez votre cinéma ou votre boîte de nuit : écrans, navigateur, DJ, sonorisation, éclairages, effets et microphone.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.18.0-6C5CE7)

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

### 📺 Écrans et médias
- Écrans de cinéma et télévisions avec **OS intégré et navigateur**.
- Écran vidéo dédié pouvant afficher un flux vidéo lié à une platine DJ.
- Médiathèque de monde pour importer et partager des images, vidéos et fichiers audio compatibles.
- Réglages de performance côté client pour les navigateurs et leur distance de chargement.

### 🎧 Son, platine DJ et microphone
- Platine DJ, enceintes, line arrays, retours de scène et outils de réglage audio.
- Microphone à main et micro oreillette, intégrables à la table DJ.
- **Boucles (loop)** sur chaque platine de la table DJ (1.17.0) : LOOP IN pour poser le départ, boucle de 1/4 à 32 temps (÷2 / ×2 ou molette), activation/coupure en direct, BPM réglable (TAP, molette). L’état est synchronisé par le serveur et le son bouclé est entendu par tous les joueurs.
- Réglages du micro : égaliseur, écho, réverbération et autotune.
- L’intégration de la voix au chat vocal nécessite **Simple Voice Chat**.

### 💡 Éclairage, effets et construction
- Équipements de scène : lyres, lasers, stroboscopes, boule disco et sols LED (dalles noires éteintes, seules les cases allumées brillent).
- Effets : fumée, flammes, confettis, CO₂, UV et éclairage de plafond.
- Décor de cinéma, salle de spectacle et bar : sièges, canapés VIP, comptoirs, néons, toilettes et éléments de construction.
- Caméras, moniteurs, ordinateur de gestion et équipements de billetterie.

### 🔊 Nouveautés 1.18.1
- Le son des navigateurs des autres mods (téléphone MinePhone : YouTube, YouTube Music) n'est plus capturé ni coupé : seuls les écrans CinemaTV passent par les enceintes.

### 🧍 Nouveautés 1.18.0 — PNJ personnalisables
- Avec **La Papeterie - PersoManager** installé, le personnel de la boîte (barmans, danseuses) reçoit un vrai personnage : visage généré, coiffure 3D, silhouette homme ou femme, poitrine en relief.
- **Outil de réglage → « Personnaliser l'apparence… »** : ouvre l'éditeur de PersoManager sur le PNJ (prénom/nom affichés, sexe, morphologie, visage, peau, tenue complète). Bouton « Nouveau visage aléatoire » pour en tirer un autre.
- Les danseuses gardent la couleur de leur tenue (bikini/lingerie) ; les barmans gardent leur gilet tant qu'aucun haut n'est choisi.
- Les PNJ acceptent les vêtements PersoManager (clic droit avec un vêtement).
- Sans PersoManager, rien ne change.

### 🍸 Nouveautés 1.15.1
- **Caisse du bar remplacée** par la **caisse enregistreuse de La Papeterie - Économie** : dans ses réglages, option **« Boîte de nuit »** et bouton **« Prix du bar… »**. Le barman sert aux prix de cette caisse (le bloc « caisse du bar » est retiré).
- **Comptoir en angle** : il se raccorde tout seul en coin intérieur ou extérieur, comme un escalier.
- **Verres et bouteilles en 3D**, ronds, textures 64 × 64. Le verre est transparent, et sa boisson (couleur et hauteur) suit le contenu réel, en main comme dans l'inventaire.
- **Clic droit sur un verre posé = le reprendre** ; un verre ne se boit qu'en main. Remplissage dose par dose avec une bouteille, comme avant.
- **Toutes les bouteilles se boivent au goulot** (clic droit maintenu dans le vide).
- **Ivresse** : en plus de la caméra, la marche zigzague. Tout se règle dans `config/cinematv-common.toml` : caméra et déplacement activables séparément, intensités, fréquence, durée et progression selon le niveau d'alcool.

### 🍸 Bar (1.10.0 → 1.13.0)
- **12 bouteilles** fabricables en survie : vodka, whisky, rhum, pastis, bière, champagne, jus d'orange, jus de pomme, cola, soda à l'orange, limonade, sirop de grenadine. Avec **Croptopia**, ses fruits et céréales (orange, citron, raisin, orge…) servent aux recettes ; sinon, des ingrédients vanilla.
- **Verres et bouteilles** (3 vitres → 4 verres) : à poser sur **n'importe quel bloc**, un par coin, **4 maximum par bloc** (verres et bouteilles mélangés) ; sur une table VIP ils se posent sur le plateau.
- **Étagère à bouteilles** (vide à la pose) et **étagère à verres** : 5 emplacements en haut, 5 en bas, objets visibles. Objet en main + clic droit = ranger dans la case visée ; main vide = reprendre. Bouteille + clic droit sur un verre = une dose (4 max, mélanges possibles). Clic droit main vide = reprendre le verre (on boit en main).
- **Ivresse selon le degré** : chaque alcool a son degré (vodka/whisky/rhum 40°, pastis 45°, champagne 12°, bière 5°). L'effet dépend de l'alcool réellement bu : un verre de whisky pur (4 doses) est bien plus fort qu'une dose de whisky allongée au cola. Le taux baisse d'une unité toutes les 2 minutes.
- **Alcool pur ou allongé** : à la caisse, un verre d'alcool fort se commande pur (2 doses) ou avec le diluant de son choix (1 dose + 3 de cola, jus, soda, limonade ou grenadine), au même prix.
- **Envie pressante** : chaque boisson remplit la vessie (jauge à côté des cœurs, visible après le premier verre). Pleine, elle inflige de légers dégâts jusqu'au passage aux **toilettes** (clic droit, accroupi = simplement s'asseoir) ou à l'**urinoir**. On peut y aller avant qu'elle soit pleine.
- **Bière à la bouteille** (clic droit maintenu) et **flûte à champagne**.
- **Commande au barman** : verre ou bouteille payé en **espèces ou par carte**, aux prix de la caisse Économie « boîte de nuit » (réglables aussi dans l'**ordinateur de gestion**, appli BAR) ; recette versée au gérant.
- **Personnel** : **barman** (clic droit = commander à la caisse la plus proche) et **danseuses** qui se promènent dans la boîte et dansent aux **barres de pole dance** (barre empilable, socle lumineux) avec l'emote Emotecraft « Casualonas (QSMP) » ou toute autre emote du dossier `emotes/`. Tenue, nom, danse, zone et rythme réglables avec l'outil de réglage.

### 🎟️ Billetterie (1.12.0)
- **Distributeur de tickets** : ticket journée, ticket semaine et **abonnement mensuel** prélevé automatiquement sur le compte bancaire (résiliable : accroupi + clic droit sur la carte). Paiement en espèces ou par carte.
- Réglages dans l'ordinateur de gestion (appli BILLETTERIE) : **nom de l'entreprise**, prix et **durée de validité** de chaque formule.
- Tickets datés avec le **calendrier du monde** de MinePhone (date et heure du jeu).
- **Validateur** : ticket ou abonnement valide = **signal redstone** de 3 s (portes, portillons…).
- Le son du club (enceintes, tables DJ, écrans) peut être enregistré dans les vidéos de MinePhone.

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
2. Téléchargez [`lapapeterie_cinematv-1.18.0.jar`](../../releases/latest) depuis les [Releases](../../releases).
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
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Mod développé par **Bready** pour la suite La Papeterie.

Tous droits réservés. Les dépendances tierces (MCEF, Simple Voice Chat) sont distribuées sous leurs propres licences.
