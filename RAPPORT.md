# Rapport — TP Jenkins Multibranch Pipeline

**Étudiant :** El Maqri Ahmed  
**Dépôt :** https://github.com/ahmedelmaqri/MultiBranchPipeLine-ElMaqriAhmed

## 1. Objectif

Mettre en place un job Jenkins de type **Multibranch Pipeline** : Jenkins découvre seul les branches du dépôt GitHub, crée un job pour chacune et exécute le `Jenkinsfile` qu'elle contient. Le même pipeline se comporte différemment selon la branche (production, intégration, fonctionnalité).

## 2. Environnement

| Composant | Version / image |
|---|---|
| Jenkins | 2.580.2 (`myjenkins-blueocean:latest`, conteneur Docker) |
| Agent de build | `my-maven-git:latest` — OpenJDK 17, Maven, Git |
| Plugins clés | Multibranch Pipeline (`workflow-multibranch`, `branch-api`), Git, Docker Pipeline, JUnit, Timestamper, Pipeline Graph View |
| Hôte | Windows 11 + Docker Desktop |

## 3. Le projet

Projet Maven Java 17 : une classe `Calculator` (addition, soustraction, multiplication, division) testée par JUnit 5, et une classe `App` qui affiche quelques calculs ainsi que la branche construite (variable `BRANCH_NAME` fournie par Jenkins). Le jar est exécutable par `java -jar`.

Trois branches :

- **main** : version de production ;
- **develop** : branche d'intégration ;
- **feature/modulo** : ajoute une opération `modulo` et son test (6 tests au lieu de 5).

## 4. Le Jenkinsfile

Différences avec un pipeline simple :

- **pas de `git clone` manuel** : dans un job multibranche, Jenkins récupère automatiquement la bonne branche (étape *Checkout SCM*) ;
- **`env.BRANCH_NAME`** : affiché dans l'étape *Infos branche* et dans les messages `post` ;
- **directive `when`** : `Package` (avec archivage du jar) ne tourne que sur `main` et `develop`, `Run` seulement sur `main`. Une branche de fonctionnalité est donc seulement compilée et testée ;
- **options** : conservation des 10 derniers builds et horodatage des logs.

Les étapes : Infos branche → Build (`mvn clean compile`) → Test (`mvn test` + publication JUnit) → Package (`mvn package` + `archiveArtifacts`) → Run (`java -jar`).

## 5. Configuration du job

- Type : *Multibranch Pipeline*, nom `MultiBranchPipeLine-ElMaqriAhmed`.
- Source de branches : Git, `https://github.com/ahmedelmaqri/MultiBranchPipeLine-ElMaqriAhmed.git` (dépôt public, sans identifiants), découverte de toutes les branches.
- Mode de construction : `Jenkinsfile` à la racine.
- Scan périodique toutes les 5 minutes : une nouvelle branche ou un nouveau commit déclenche un build sans intervention ; une branche supprimée sur GitHub voit son job supprimé.

## 6. Résultats

Le premier scan a trouvé un `Jenkinsfile` sur les 3 branches et lancé un build pour chacune. Les trois se terminent en **SUCCESS** :

| Branche | Durée | Tests | Étapes ignorées | Jar archivé |
|---|---|---|---|---|
| main | 1 min 4 s | 5/5 | aucune | oui |
| develop | 1 min 38 s | 5/5 | Run | oui |
| feature/modulo | 51 s | 6/6 | Package, Run | non |

Sortie de l'étape Run sur `main` :

```
=== TP MultiBranch Pipeline - El Maqri Ahmed ===
Branche : main
12 + 30 = 42
50 - 8  = 42
6 x 7   = 42
84 / 2  = 42.0
Application exécutée avec succès.
```

Les captures sont dans le [README](README.md#captures-dexécution).

## 7. Difficultés

| Problème | Solution |
|---|---|
| Après un redémarrage du conteneur Jenkins, l'utilisateur `jenkins` perd l'accès au socket Docker (`permission denied … docker.sock`) | `docker exec -u root jenkins chmod 666 /var/run/docker.sock` |
| Dans un job multibranche, le nom de la branche `feature/modulo` est encodé (`feature%2Fmodulo`) dans les URL Jenkins | Rien à corriger : Jenkins l'affiche correctement, seule l'URL est encodée |

## 8. Conclusion

Le pipeline multibranche évite de créer un job à la main par branche : chaque branche poussée sur GitHub est détectée et construite avec son propre `Jenkinsfile`. La directive `when` permet de garder un seul fichier tout en réservant le packaging et l'exécution aux branches stables, tandis que les branches de fonctionnalité sont validées (compilation + tests) avant d'être fusionnées.
