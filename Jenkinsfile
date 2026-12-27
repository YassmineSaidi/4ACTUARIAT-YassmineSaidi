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

        stage('Gitleaks Secret Scan') {
            steps {
                sh '''
                    set -eu
                    mkdir -p security-reports/gitleaks
                    rm -f security-reports/gitleaks/gitleaks.html
                    gitleaks git . \
                        --log-opts="--all" \
                        --redact=100 \
                        --exit-code 10 \
                        --report-format template \
                        --report-template ci/gitleaks-report.tmpl \
                        --report-path security-reports/gitleaks/gitleaks.html
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'security-reports/gitleaks/gitleaks.html',
                                     allowEmptyArchive: true
                    publishHTML(target: [
                        reportDir: 'security-reports/gitleaks',
                        reportFiles: 'gitleaks.html',
                        reportName: 'Gitleaks Security Report',
                        keepAll: true,
                        alwaysLinkToLastBuild: true,
                        allowMissing: true
                    ])
                }
            }
        }

        stage('Ansible Validation') {
            steps {
                sh '''
                    set -eu
                    ansible-playbook -i localhost, infra/ansible/port-forward.yml --syntax-check
                    ansible-playbook -i localhost, infra/ansible/ngrok.yml --syntax-check
                    ansible-playbook -i localhost, infra/ansible/jenkins-token.yml --syntax-check
                '''
            }
        }

        stage('Terraform Validation') {
            steps {
                dir('infra/terraform') {
                    sh '''
                        set -eu
                        export TF_IN_AUTOMATION=1
                        export TF_DATA_DIR="$(mktemp -d)"
                        trap 'rm -rf "$TF_DATA_DIR"' EXIT

                        terraform fmt -check -recursive
                        terraform init -backend=false -input=false -lockfile=readonly
                        terraform validate
                    '''
                }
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
                sh 'docker build --pull --no-cache -t "$BACKEND_IMAGE:$IMAGE_TAG" backend'
            }
        }

        stage('Build Docker Frontend') {
            steps {
                sh 'docker build --pull --no-cache -t "$FRONTEND_IMAGE:$IMAGE_TAG" frontend'
            }
        }

        stage('Trivy Backend Scan') {
            steps {
                sh '''
                    set -eu
                    mkdir -p security-reports/backend
                    rm -f security-reports/backend/trivy.html
                    trivy image --timeout 30m \
                        --parallel 1 \
                        --scanners vuln \
                        --severity HIGH,CRITICAL \
                        --exit-code 1 \
                        --format template \
                        --template "@ci/trivy-report.tpl" \
                        --output security-reports/backend/trivy.html \
                        "$BACKEND_IMAGE:$IMAGE_TAG"
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'security-reports/backend/trivy.html',
                                     allowEmptyArchive: true
                    publishHTML(target: [
                        reportDir: 'security-reports/backend',
                        reportFiles: 'trivy.html',
                        reportName: 'Trivy Backend Report',
                        keepAll: true,
                        alwaysLinkToLastBuild: true,
                        allowMissing: true
                    ])
                }
            }
        }

        stage('Trivy Frontend Scan') {
            steps {
                sh '''
                    set -eu
                    mkdir -p security-reports/frontend
                    rm -f security-reports/frontend/trivy.html
                    trivy image --timeout 30m \
                        --parallel 1 \
                        --scanners vuln \
                        --severity HIGH,CRITICAL \
                        --exit-code 1 \
                        --format template \
                        --template "@ci/trivy-report.tpl" \
                        --output security-reports/frontend/trivy.html \
                        "$FRONTEND_IMAGE:$IMAGE_TAG"
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'security-reports/frontend/trivy.html',
                                     allowEmptyArchive: true
                    publishHTML(target: [
                        reportDir: 'security-reports/frontend',
                        reportFiles: 'trivy.html',
                        reportName: 'Trivy Frontend Report',
                        keepAll: true,
                        alwaysLinkToLastBuild: true,
                        allowMissing: true
                    ])
                }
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

        stage('Remote Windows Smoke Test') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    timeout(time: 3, unit: 'MINUTES') {
                        node('windows-agent') {
                            bat '''
                                @echo off
                                echo Agent Windows:
                                hostname
                                powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; $front=Invoke-WebRequest -UseBasicParsing -TimeoutSec 30 -Uri 'http://192.168.33.10:30080/'; if ($front.StatusCode -ne 200) { throw 'Frontend inaccessible' }; Write-Host 'Frontend: HTTP 200'; $api=Invoke-WebRequest -UseBasicParsing -TimeoutSec 30 -Uri 'http://192.168.33.10:30080/api/entreprise/all'; if ($api.StatusCode -ne 200 -or -not $api.Content.TrimStart().StartsWith('[')) { throw 'API invalide' }; $data=ConvertFrom-Json -InputObject $api.Content; Write-Host ('Entreprises recuperees: ' + @($data).Count); Write-Host 'Remote Smoke Test: OK'"
                                exit /b %ERRORLEVEL%
                            '''
                        }
                    }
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
            script {
                def result = currentBuild.currentResult
                if (result == 'SUCCESS' || result == 'FAILURE' || result == 'UNSTABLE') {
                    def color = result == 'SUCCESS' ? '#15803d' : (result == 'UNSTABLE' ? '#b45309' : '#b91c1c')
                    def message = result == 'SUCCESS' ?
                        'Déploiement Kubernetes et test fonctionnel réussis.' :
                        (result == 'UNSTABLE' ? 'Pipeline instable : vérifier le test distant ou les autres avertissements dans Jenkins.' : 'Échec du pipeline. Consulte la console pour identifier le stage en erreur et vérifier le résultat du rollback éventuel.')
                    def tagLabel = result == 'SUCCESS' ? 'Tag déployé' : 'Tag prévu'
                    try {
                        emailext(
                            to: '$DEFAULT_RECIPIENTS',
                            from: 'onboarding@resend.dev',
                            subject: "[${result}] GestionProjets - Build #${env.BUILD_NUMBER}",
                            mimeType: 'text/html',
                            attachLog: false,
                            body: """
                            <div style="font-family:Arial,sans-serif;background:#f1f5f9;padding:20px">
                              <div style="max-width:600px;background:white;padding:24px;border-radius:10px">
                                <h2 style="color:#1e3a8a">GestionProjets · Pipeline CI/CD</h2>
                                <h2 style="color:${color}">${result}</h2>
                                <p>${message}</p>
                                <hr>
                                <p><b>Projet</b> — ${env.JOB_NAME}</p>
                                <p><b>Build</b> — #${env.BUILD_NUMBER}</p>
                                <p><b>Durée à l’envoi</b> — ${currentBuild.durationString}</p>
                                <p><b>Branche</b> — main</p>
                                <p><b>${tagLabel}</b> — ${env.IMAGE_TAG}</p>
                                <p><b>Environnement</b> — Kubernetes Minikube</p>
                                <p><b>Namespace</b> — ${env.NAMESPACE}</p>
                                <p style="padding:18px 0">
                                  <a href="${env.BUILD_URL}console" style="background:#1d4ed8;color:white;padding:12px;text-decoration:none;border-radius:5px">Consulter la console Jenkins</a>
                                </p>
                                <p style="color:#475569;font-size:12px">DevOps · Yassmine Saidi · 4ACTUARIAT</p>
                              </div>
                            </div>
                            """
                        )
                        echo 'Étape email terminée. Vérifier la livraison dans Resend.'
                    } catch (Exception e) {
                        echo "Erreur de notification email : ${e.message}"
                    }
                }
            }
            sh 'rm -f index-smoke.html api-smoke.json'
        }
    }
}
