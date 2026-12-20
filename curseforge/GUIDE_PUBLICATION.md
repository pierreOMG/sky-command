# Publier Sky Command sur CurseForge

## 0. À personnaliser AVANT de compiler
- `src/main/resources/fabric.mod.json` : remplacez `VOTRE_PSEUDO` (champ `authors`) par votre pseudo.
- `LICENSE` : remplacez `VOTRE_PSEUDO` par votre nom ou pseudo.
- Remplacez si vous le souhaitez les textures de `assets/skycommand/textures/item/` (même noms de fichiers).

## 1. Obtenir le .jar
**Option A, sur votre PC** (JDK 21 installé) : `./gradlew build` (Windows : `gradlew.bat build`).
Le fichier à publier est `build/libs/sky-command-1.4.0.jar` (PAS celui qui finit par `-sources`).

**Option B, sans rien installer** : créez un dépôt GitHub, envoyez-y ce dossier, ouvrez l'onglet
*Actions* > *build* > dernier run > *Artifacts* > `sky-command-jar`. Le .jar est dedans.

## 2. Tester AVANT de publier
- Lancez Minecraft 1.21.1 avec Fabric + Fabric API + votre .jar.
- Vérifiez : onglets créatifs, les 9 stratagèmes, les 8 armes, quelques recettes, un serveur local.
- Prenez de vraies captures d'écran en jeu (touche F2) : CurseForge les préfère aux maquettes.

## 3. Créer le projet
1. Compte sur https://www.curseforge.com puis la console auteurs : *Create a project* > **Minecraft** > **Mods**.
2. Nom : `Sky Command`. Résumé : voir `SUMMARY.txt` (200 caractères max).
3. Description : collez `description.html` en mode « source » de l'éditeur.
4. Logo : `logo-512.png`. Captures : dossier `screenshots/`.
5. Catégories conseillées : *Armor, Tools, and Weapons* et *Adventure and RPG*.
6. Licence : MIT (le fichier `LICENSE`). Ajoutez vos liens (code source, issues) si vous en avez.

## 4. Envoyer le fichier
- Fichier : `sky-command-1.4.0.jar`
- Version du jeu : **1.21.1**  |  Mod loader : **Fabric**  |  Java : **21**
- Environnement : client **et** serveur
- Dépendance : **Fabric API** en *Required dependency*
- Changelog : contenu de `CHANGELOG.md`
- Type de release : **Beta** pour une première version, puis *Release* une fois testée.

## 5. Validation
Soumettez le projet : il est relu par la modération de CurseForge avant d'être public.
Contenu 100 % original (noms, textures, code) : ne citez ni ne copiez de marque ou d'oeuvre tierce dans la fiche.
