# MultiBranchPipeLine-ElMaqriAhmed

TP **Jenkins Multibranch Pipeline** : un projet Java/Maven construit automatiquement par Jenkins sur **chaque branche** du dépôt. Jenkins scanne le dépôt GitHub, crée un job par branche contenant un `Jenkinsfile`, et le pipeline adapte ses étapes à la branche construite.

Rapport du TP : [RAPPORT.md](RAPPORT.md)

## Contenu du dépôt

| Élément | Rôle |
|---|---|
| [`Jenkinsfile`](Jenkinsfile) | Pipeline déclaratif multibranche |
| [`maven/`](maven) | Projet Maven (Java 17, JUnit 5) |
| [`maven/src/main/java/ma/tp/multibranch/Calculator.java`](maven/src/main/java/ma/tp/multibranch/Calculator.java) | Classe métier (opérations arithmétiques) |
| [`maven/src/main/java/ma/tp/multibranch/App.java`](maven/src/main/java/ma/tp/multibranch/App.java) | Point d'entrée, affiche la branche construite |
| [`maven/src/test/java/ma/tp/multibranch/CalculatorTest.java`](maven/src/test/java/ma/tp/multibranch/CalculatorTest.java) | Tests unitaires JUnit 5 |
| [`captures/`](captures) | Captures d'exécution du pipeline |

## Branches

| Branche | Rôle | Étapes exécutées |
|---|---|---|
| `main` | Production | Infos branche → Build → Test → Package → **Run** |
| `develop` | Intégration | Infos branche → Build → Test → Package |
| `feature/modulo` | Nouvelle fonctionnalité (opération modulo + 1 test) | Infos branche → Build → Test |

Les étapes conditionnelles utilisent la directive `when { branch … }` :

```groovy
stage('Package') {
    when { anyOf { branch 'main'; branch 'develop' } }
    ...
}
stage('Run') {
    when { branch 'main' }
    ...
}
```

## Compiler sans Jenkins

```bash
cd maven
mvn clean package
java -jar target/maven-0.0.1-SNAPSHOT.jar
```

## Captures d'exécution

### 1. Le job multibranche : 3 branches détectées, toutes en succès
![Branches du job multibranche](captures/01-branches.png)

### 2. Scan des branches : Jenkinsfile trouvé sur develop, main et feature/modulo
![Scan des branches](captures/02-scan-branches.png)

### 3. Branche `main` : toutes les étapes, jusqu'à Run
![Étapes main](captures/03-main-stages.png)

### 4. Branche `develop` : Run ignorée (condition `when`)
![Étapes develop](captures/04-develop-stages.png)

### 5. Branche `feature/modulo` : Package et Run ignorées
![Étapes feature/modulo](captures/05-feature-stages.png)

### 6. Résultats JUnit sur `main` : 5 tests sur 5 réussis
![Tests JUnit](captures/06-main-tests.png)

### 7. Console de `main` : exécution du jar et `Finished: SUCCESS`
![Console main](captures/07-main-console-run.png)
