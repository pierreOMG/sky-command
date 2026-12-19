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
