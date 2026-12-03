// Pipeline multibranche : Jenkins crée un job par branche du dépôt
// et exécute ce Jenkinsfile sur chacune d'elles.
pipeline {
    agent {
        docker {
            // Image contenant Maven (JDK 17) et Git
            image 'my-maven-git:latest'
            // Réutilise le cache Maven local entre les builds
            args '-v $HOME/.m2:/root/.m2'
        }
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
    }

    stages {
        stage('Infos branche') {
            steps {
                echo "Branche construite : ${env.BRANCH_NAME}"
                sh 'git log -1 --oneline'
            }
        }

        stage('Build') {
            steps {
                dir('maven') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Test') {
            steps {
                dir('maven') {
                    sh 'mvn -B test'
                }
            }
            post {
                always {
                    junit 'maven/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            // Le livrable n'est produit que pour main et develop
            when {
                anyOf { branch 'main'; branch 'develop' }
            }
            steps {
                dir('maven') {
                    sh 'mvn -B package -DskipTests'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Run') {
            // Exécution du jar uniquement sur la branche de production
            when {
                branch 'main'
            }
            steps {
                dir('maven') {
                    sh 'java -jar target/maven-0.0.1-SNAPSHOT.jar'
                }
            }
        }
    }

    post {
        success { echo "Pipeline réussi sur la branche ${env.BRANCH_NAME}." }
        failure { echo "Le pipeline a échoué sur la branche ${env.BRANCH_NAME}." }
    }
}
