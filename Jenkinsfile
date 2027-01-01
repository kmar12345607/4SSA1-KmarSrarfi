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
                    // Affiche la couverture JaCoCo dans Jenkins (plugin Coverage)
                    recordCoverage(id: 'coverage-backend', name: 'Coverage Backend (Spring)',
                        tools: [[parser: 'JACOCO', pattern: 'backend/target/site/jacoco/jacoco.xml']])
                }
            }
        }

        stage('Tests frontend (Angular)') {
            steps {
                // Node n'est pas installe dans la VM : les tests tournent dans un conteneur node
                sh '''
                    docker run --rm -u $(id -u):$(id -g) -e HOME=/tmp \
                        -v "$WORKSPACE/frontend":/app -w /app node:24-alpine \
                        sh -c "npm ci --no-audit --no-fund && npx ng test --watch=false --coverage"
                '''
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'frontend/test-results/junit.xml'
                    recordCoverage(id: 'coverage-frontend', name: 'Coverage Frontend (Angular)',
                        tools: [[parser: 'COBERTURA', pattern: 'frontend/coverage/frontend/cobertura-coverage.xml']])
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

        stage('Test de l application') {
            steps {
                // Verifie que l'application deployee sur Kubernetes repond (smoke test)
                sh '''
                    NODE_IP=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[0].address}')
                    echo "Noeud Kubernetes : $NODE_IP"
                    for i in $(seq 1 12); do
                        curl -sf -o /dev/null http://$NODE_IP:30089/entreprise/all && break
                        echo "Backend pas encore pret, nouvel essai dans 5 s..."
                        sleep 5
                    done
                    curl -sf http://$NODE_IP:30089/entreprise/all
                    echo ""
                    echo "API CRUD : OK"
                    curl -sf -o /dev/null http://$NODE_IP:30089/v3/api-docs
                    echo "Swagger (OpenAPI) : OK"
                    curl -sf -o /dev/null http://$NODE_IP:30080/
                    echo "Frontend : OK"
                    kubectl -n gestion-projets get all
                '''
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
            // Notification par e-mail a la fin du pipeline (plugin Email Extension)
            emailext(
                to: '$DEFAULT_RECIPIENTS',
                subject: "Jenkins - ${env.JOB_NAME} #${env.BUILD_NUMBER} : ${currentBuild.currentResult}",
                mimeType: 'text/html',
                body: """
                    <h2>Pipeline ${env.JOB_NAME} - build #${env.BUILD_NUMBER}</h2>
                    <p><b>Resultat :</b> ${currentBuild.currentResult}</p>
                    <p><b>Duree :</b> ${currentBuild.durationString.replace(' and counting', '')}</p>
                    <p><b>Details :</b> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
                    <p>Application : http://192.168.33.10:4200 - Swagger : http://192.168.33.10:8089/swagger-ui/index.html</p>
                """,
                attachLog: currentBuild.currentResult != 'SUCCESS'
            )
        }
    }
}