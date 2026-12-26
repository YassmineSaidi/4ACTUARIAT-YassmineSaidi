pipeline {
    agent any

    tools {
        nodejs 'NodeJS22'
    }

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        CI = 'true'
        NG_CLI_ANALYTICS = 'false'
        MAVEN_OPTS = '-Xmx512m'

        BACKEND_IMAGE = 'yassminesaidi/yassminesaidi-4actuariat-gestionprojets-backend'
        FRONTEND_IMAGE = 'yassminesaidi/yassminesaidi-4actuariat-gestionprojets-frontend'

        IMAGE_TAG = "1.0.0-${env.BUILD_NUMBER}"

        KUBECONFIG = '/var/lib/jenkins/.kube/gestionprojets.conf'
        NAMESPACE = 'gestionprojets'
        APP_URL = 'http://192.168.49.2:30080'
    }

    stages {

        stage('Checkout Git') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/YassmineSaidi/4ACTUARIAT-YassmineSaidi.git'
            }
        }

        stage('Maven Compile') {
            steps {
                dir('backend') {
                    sh 'bash ./mvnw -B clean compile'
                }
            }
        }

        stage('Maven Test') {
            steps {
                dir('backend') {
                    withCredentials([usernamePassword(
                        credentialsId: 'gestionprojets-mysql-credentials',
                        usernameVariable: 'SPRING_DATASOURCE_USERNAME',
                        passwordVariable: 'SPRING_DATASOURCE_PASSWORD'
                    )]) {
                        withEnv([
                            'SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/test_db'
                        ]) {
                            sh 'bash ./mvnw -B test'
                        }
                    }
                }
            }
        }

        stage('Maven Package') {
            steps {
                dir('backend') {
                    sh 'bash ./mvnw -B package -DskipTests'
                }
            }
        }

        stage('Maven Install') {
            steps {
                dir('backend') {
                    sh 'bash ./mvnw -B install -DskipTests'
                }
            }
        }

        stage('JaCoCo Coverage') {
            steps {
                dir('backend') {
                    sh 'bash ./mvnw -B jacoco:report'
                    sh 'test -s target/site/jacoco/jacoco.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv(
                        installationName: 'sq1',
                        credentialsId: 'gestionprojets-sonar-token'
                    ) {
                        sh '''
                            bash ./mvnw -B \
                            org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                            -Dsonar.projectKey=DevOps-Gestion-Projets \
                            -Dsonar.projectName="DevOps Gestion Projets" \
                            -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Angular Install') {
            steps {
                dir('frontend') {
                    sh 'npm ci'
                }
            }
        }

        stage('Angular Build') {
            steps {
                dir('frontend') {
                    sh 'npm run build'
                }
            }
        }

        stage('Build Docker Backend') {
            steps {
                sh 'docker build -t "$BACKEND_IMAGE:$IMAGE_TAG" backend'
            }
        }

        stage('Build Docker Frontend') {
            steps {
                sh 'docker build -t "$FRONTEND_IMAGE:$IMAGE_TAG" frontend'
            }
        }

        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        set -eu
                        set +x

                        DOCKER_CONFIG=$(mktemp -d)
                        export DOCKER_CONFIG
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                        printf '%s' "$DOCKER_PASS" | docker login \
                            -u "$DOCKER_USER" --password-stdin

                        docker push "$BACKEND_IMAGE:$IMAGE_TAG"
                        docker push "$FRONTEND_IMAGE:$IMAGE_TAG"
                    '''
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar,backend/target/site/jacoco/**/*,frontend/dist/**/*',
                                 fingerprint: true
            }
        }

        stage('Check Kubernetes') {
            steps {
                retry(3) {
                    sh '''
                        set -eu

                        test -r "$KUBECONFIG"

                        kubectl --request-timeout=30s \
                            get pods -n "$NAMESPACE"

                        kubectl --request-timeout=30s \
                            auth can-i patch deployment/backend \
                            -n "$NAMESPACE"

                        kubectl --request-timeout=30s \
                            auth can-i patch deployment/frontend \
                            -n "$NAMESPACE"
                    '''
                }

                script {
                    env.OLD_BACKEND = sh(
                        script: '''
                            kubectl --request-timeout=30s \
                            get deployment backend -n "$NAMESPACE" \
                            -o jsonpath='{.spec.template.spec.containers[0].image}'
                        ''',
                        returnStdout: true
                    ).trim()

                    env.OLD_FRONTEND = sh(
                        script: '''
                            kubectl --request-timeout=30s \
                            get deployment frontend -n "$NAMESPACE" \
                            -o jsonpath='{.spec.template.spec.containers[0].image}'
                        ''',
                        returnStdout: true
                    ).trim()

                    if (!env.OLD_BACKEND || !env.OLD_FRONTEND) {
                        error('Impossible de récupérer les anciennes images')
                    }

                    echo "Image backend précédente : ${env.OLD_BACKEND}"
                    echo "Image frontend précédente : ${env.OLD_FRONTEND}"
                }
            }
        }

        stage('Deploy Backend Kubernetes') {
            steps {
                script {
                    env.DEPLOY_STARTED = 'true'
                }

                sh '''
                    kubectl --request-timeout=30s set image \
                        deployment/backend \
                        backend="$BACKEND_IMAGE:$IMAGE_TAG" \
                        -n "$NAMESPACE"
                '''

                retry(2) {
                    sh '''
                        kubectl rollout status deployment/backend \
                            -n "$NAMESPACE" --timeout=600s
                    '''
                }
            }
        }

        stage('Deploy Frontend Kubernetes') {
            steps {
                sh '''
                    kubectl --request-timeout=30s set image \
                        deployment/frontend \
                        frontend="$FRONTEND_IMAGE:$IMAGE_TAG" \
                        -n "$NAMESPACE"
                '''

                retry(2) {
                    sh '''
                        kubectl rollout status deployment/frontend \
                            -n "$NAMESPACE" --timeout=600s
                    '''
                }
            }
        }

        stage('Verify Kubernetes Deployment') {
            steps {
                retry(3) {
                    sh '''
                        set -eu

                        kubectl --request-timeout=30s \
                            get pods -n "$NAMESPACE" -o wide

                        kubectl --request-timeout=30s \
                            get deployments -n "$NAMESPACE"

                        kubectl --request-timeout=30s \
                            get services -n "$NAMESPACE"

                        BACKEND_CURRENT=$(kubectl --request-timeout=30s \
                            get deployment backend -n "$NAMESPACE" \
                            -o jsonpath='{.spec.template.spec.containers[0].image}')

                        FRONTEND_CURRENT=$(kubectl --request-timeout=30s \
                            get deployment frontend -n "$NAMESPACE" \
                            -o jsonpath='{.spec.template.spec.containers[0].image}')

                        test "$BACKEND_CURRENT" = "$BACKEND_IMAGE:$IMAGE_TAG"
                        test "$FRONTEND_CURRENT" = "$FRONTEND_IMAGE:$IMAGE_TAG"

                        echo "Déploiement Kubernetes vérifié"
                    '''
                }
            }
        }

        stage('Smoke Test') {
            steps {
                retry(3) {
                    sh '''
                        set -eu

                        echo "Test du frontend Angular"

                        curl -fsS --max-time 30 \
                            "$APP_URL/" -o index-smoke.html

                        grep -qi '<html' index-smoke.html

                        echo "Test de communication Frontend Backend MySQL"

                        curl -fsS --max-time 30 \
                            "$APP_URL/api/entreprise/all" \
                            -o api-smoke.json

                        python3 -c 'import json,sys; data=json.load(open("api-smoke.json")); print("Nombre entreprises :",len(data)); sys.exit(0 if isinstance(data,list) else 1)'

                        echo "Smoke Test réussi"
                    '''
                }
            }
        }
    }

    post {

        success {
            echo 'Pipeline CI/CD terminé avec succès !'
            echo "Images publiées avec le tag ${IMAGE_TAG}"
            echo 'Déploiement Kubernetes réussi !'
            echo 'Test fonctionnel réussi !'
        }

        failure {
            echo 'Échec du pipeline.'

            script {
                if (env.DEPLOY_STARTED == 'true') {

                    echo 'Début du rollback automatique'

                    int rollbackStatus = sh(
                        returnStatus: true,
                        script: '''
                            failed=0

                            for app in frontend backend; do

                                if [ "$app" = "backend" ]; then
                                    OLD="$OLD_BACKEND"
                                    TARGET="$BACKEND_IMAGE:$IMAGE_TAG"
                                else
                                    OLD="$OLD_FRONTEND"
                                    TARGET="$FRONTEND_IMAGE:$IMAGE_TAG"
                                fi

                                CURRENT=$(kubectl --request-timeout=30s \
                                    get deployment "$app" \
                                    -n "$NAMESPACE" \
                                    -o jsonpath='{.spec.template.spec.containers[0].image}') || {
                                        failed=1
                                        continue
                                    }

                                if [ "$CURRENT" = "$OLD" ]; then
                                    continue
                                fi

                                if [ "$CURRENT" != "$TARGET" ]; then
                                    echo "Modification externe détectée"
                                    failed=1
                                    continue
                                fi

                                kubectl --request-timeout=30s set image \
                                    "deployment/$app" "$app=$OLD" \
                                    -n "$NAMESPACE" || {
                                        failed=1
                                        continue
                                    }

                                kubectl rollout status "deployment/$app" \
                                    -n "$NAMESPACE" --timeout=600s || failed=1

                            done

                            exit "$failed"
                        '''
                    )

                    if (rollbackStatus == 0) {
                        echo 'Anciennes images restaurées ou déjà présentes'
                    } else {
                        echo 'Rollback incomplet, vérification nécessaire'
                    }
                }
            }
        }

        cleanup {
            sh 'rm -f index-smoke.html api-smoke.json'
        }
    }
}
