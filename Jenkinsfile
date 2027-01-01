pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        // Identifiants Docker Hub enregistrés dans Jenkins
        // -> DOCKERHUB_USR (nom d'utilisateur) et DOCKERHUB_PSW (token)
        DOCKERHUB = credentials('dockerhub-credentials')
    }

    stages {

        stage('Recuperation du code') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-credentials',
                    url: 'https://github.com/kmar12345607/4SSA1-KmarSrarfi.git'
            }
        }

        stage('Nettoyage') {
            steps {
                dir('backend') {
                    sh 'mvn clean'
                }
            }
        }

        stage('Compilation') {
            steps {
                dir('backend') {
                    sh 'mvn compile'
                }
            }
        }

        stage('Tests unitaires') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonarqube') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Generation du JAR') {
            steps {
                dir('backend') {
                    sh 'mvn package -DskipTests'
                }
            }
        }

        stage('Build images Docker') {
            steps {
                sh 'docker build -t $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-backend:latest -t $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-backend:$BUILD_NUMBER backend'
                sh 'docker build -t $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-frontend:latest -t $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-frontend:$BUILD_NUMBER frontend'
            }
        }

        stage('Push Docker Hub') {
            steps {
                sh 'echo $DOCKERHUB_PSW | docker login -u $DOCKERHUB_USR --password-stdin'
                sh 'docker push $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-backend:latest'
                sh 'docker push $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-backend:$BUILD_NUMBER'
                sh 'docker push $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-frontend:latest'
                sh 'docker push $DOCKERHUB_USR/srarfikmar-4ssa1-gestionprojets-frontend:$BUILD_NUMBER'
            }
        }

        stage('Docker Compose') {
            steps {
                sh 'docker compose down || true'
                sh 'docker compose up -d'
                sh 'docker compose ps'
            }
        }

        stage('Deploiement Kubernetes') {
            steps {
                sh 'kubectl apply -f k8s/'
                sh 'kubectl -n gestion-projets rollout restart deployment/backend deployment/frontend'
                sh 'kubectl -n gestion-projets rollout status deployment/backend --timeout=600s'
                sh 'kubectl -n gestion-projets rollout status deployment/frontend --timeout=300s'
                sh 'kubectl -n gestion-projets get pods,svc'
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            echo 'Pipeline termine : application disponible sur http://192.168.33.10:4200'
        }
        always {
            sh 'docker logout || true'
        }
    }
}