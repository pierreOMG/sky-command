# Sky Command (Fabric 1.21.1)

Mod original de soutien orbital : 9 stratagèmes et 8 armes. Tout est craftable en survie et
disponible dans deux onglets créatifs.

## Stratagèmes (clic droit sur un bloc visé, 100 blocs max)
| Objet | Effet | Recharge |
|---|---|---|
| Lance orbitale | 1 impact énorme + foudre (3 s) | 30 s |
| Passage du Faucon | 7 bombes en ligne | 20 s |
| Orage d'acier | 14 obus aléatoires (rayon 12) | 60 s |
| Caisse de ravitaillement | nourriture, flèches, fer, poudre, TNT | 60 s |
| Tempête de feu | 10 explosions incendiaires (rayon 8) | 45 s |
| Rideau de fumée | ralentit/affaiblit les créatures 10 s | 40 s |
| Balise de soin | régénération + résistance aux joueurs proches 10 s | 60 s |
| Escouade de gardes | 2 golems de fer alliés | 90 s |
| Laser orbital | faisceau qui brûle tout sauf les joueurs, 10 s | 90 s |

## Armes (clic droit, maintenir pour la cadence)
| Arme | Particularité |
|---|---|
| Fusil à impulsion | tir rapide, 60 blocs |
| Pistolet de service | arme de poing, 35 blocs |
| Fusil à dispersion | 8 plombs |
| Lanceur d'arcs | l'éclair rebondit sur 3 monstres |
| Canon à rail | 28 dégâts, 120 blocs, repousse |
| Lance-flammes | cône de feu |
| Lance-grenades | grenade explosive (1,5 s) |
| Matraque à choc | mêlée : lenteur + faiblesse |

## Compiler
JDK 21 requis : `./gradlew build` (Windows : `gradlew.bat build`).
Le .jar est dans `build/libs/` (celui sans `-sources`). À placer dans `mods/` avec Fabric Loader 0.16+ et Fabric API 1.21.1.

## Publication
Voir `curseforge/GUIDE_PUBLICATION.md` (fiche, logo, résumé, changelog prêts à l'emploi).

## Version 1.1
Vaisseau visible, charges qui tombent réellement, armes 3D avec munitions (Maj + clic droit pour recharger, 1 pack de munitions).

## Terminal de stratagèmes (1.2)
Maintenez **V**, saisissez le code avec les **flèches du clavier** : une balise arrive dans l'inventaire.
Équipez-la et lancez-la (clic droit) : le stratagème arrive là où elle atterrit.
Il faut avoir l'objet du stratagème dans l'inventaire (Créatif : pas nécessaire).
Codes : Lance orbitale ↑↑→↓ | Passage du Faucon →↑←↓ | Orage d'acier ↓↓→↑ | Caisse de ravitaillement ↑←→↓ |
Tempête de feu ←←↓↑ | Rideau de fumée ↓↑↓← | Balise de soin →↓←↑ | Escouade de gardes ←↓→→ | Laser orbital →→↓←

## Les 28 stratagèmes et leurs codes (version 1.3)
| Stratagème | Code |
|---|---|
| Lance orbitale | ↑ ↑ → ↓ |
| Passage du Faucon | → ↑ ← ↓ |
| Orage d'acier | ↓ ↓ → ↑ |
| Caisse de ravitaillement | ↑ ← → ↓ |
| Tempête de feu | ← ← ↓ ↑ |
| Rideau de fumée | ↓ ↑ ↓ ← |
| Balise de soin | → ↓ ← ↑ |
| Escouade de gardes | ← ↓ → → |
| Laser orbital | → → ↓ ← |
| Frappe de précision | → → ↑ ↓ ↑ |
| Lance colossale | ↑ ↑ ↓ ↑ ← |
| Pluie de météores | ↑ ← → ← ↑ |
| Frappe en grappe | ↓ ← ↑ ← ↑ |
| Tapis de bombes | → ↓ ↑ ← → |
| Mitraillage | → ← → ↓ ← |
| Mur de feu | ↓ ↓ ← ↑ → |
| Onde de choc | → ← ↑ ← ↑ |
| Puits gravitationnel | → ← ← ↓ ↓ |
| Impulsion EMP | ↓ → ↑ ↑ ← |
| Nuage toxique | ← → ← ← ↑ |
| Laser balayeur | ← → ← ↓ ↑ |
| Tourelle automatique | ↓ ← ↑ ← → |
| Mortier automatique | ↓ → ↑ ↓ ← |
| Dôme de bouclier | ↓ → ← ↑ → |
| Champ de mines | ↑ → ↑ ← ← |
| Caisse de munitions | ← ↑ ↑ ← → |
| Caisse d'équipement | ← ↓ ← → ← |
| Caisse médicale | ↑ → ← ↓ → |

## Armes de soutien (version 1.4)
Caisse livrée par le vaisseau : l'arme chargée + 4 packs de munitions.
| Stratagème | Code |
|---|---|
| Livraison : Canon à rail | → ↓ ← ↓ → |
| Livraison : Lance-flammes | ↓ → ↓ ← ↓ |
| Livraison : Lance-grenades | ← ↑ ← ↓ → |
| Livraison : Lanceur d'arcs | ↑ ↓ ↓ ← ↓ |
| Livraison : Fusil à dispersion | ↑ → ↓ ← ← |
