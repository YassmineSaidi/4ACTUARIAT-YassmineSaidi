pipeline {
    agent any

    tools {
        nodejs 'NodeJS22'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }

    environment {
        CI = 'true'
        NG_CLI_ANALYTICS = 'false'
        MAVEN_OPTS = '-Xmx512m'
    }

    stages {

        stage('Checkout Git') {
            steps {
                checkout scm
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
                        withEnv(['SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/test_db']) {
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

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar,frontend/dist/**/*',
                                 fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Pipeline CI réussi !'
        }

        failure {
            echo 'Pipeline CI échoué !'
        }
    }
}
