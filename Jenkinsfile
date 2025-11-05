pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
    }

    environment {
        // Ajuste estes valores:
        FROM_EMAIL = 'jenkins.i.notifier@gmail.com'
        FROM_NAME  = 'Jenkins'
        TO_EMAIL   = 'enzomtrevisan@gmail.com'
    }

    stages {
        stage('Checkout') {
            agent any
            steps {
                checkout scm
            }
        }

        stage('Node API - Install & Lint') {
            steps {
                dir('api-node') {
                    script {
                        docker.image('node:20-bullseye').inside('-u root:root') {
                            withEnv(['NPM_CONFIG_CACHE=/tmp/npm-cache']) {
                                sh '''
                                    if [ -f package-lock.json ] || [ -f npm-shrinkwrap.json ]; then
                                        npm ci
                                    else
                                        npm install
                                    fi
                                '''
                                sh 'npm run lint'
                            }
                        }
                    }
                }
            }
        }

        stage('Spring API - Build & Test') {
            steps {
                dir('api-spring') {
                    script {
                        docker.image('maven:3.9.6-eclipse-temurin-17').inside('-u root:root') {
                            withEnv(['MAVEN_CONFIG=/tmp/maven-cache']) {
                                sh 'chmod +x mvnw'
                                sh './mvnw -B clean verify'
                            }
                        }
                    }
                }
            }
        }
    }

post {
        success {
            // Envia e-mail de SUCESSO via Brevo (HTTPS) usando um container com curl
            withCredentials([string(credentialsId: 'brevo-api-key', variable: 'BREVO_API_KEY')]) {
                script {
                    docker.image('curlimages/curl:8.10.1').inside {
                        sh '''
                            set +x
                            curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \
                              -H "api-key: ${BREVO_API_KEY}" \
                              -H "Content-Type: application/json" \
                              -d "{
                                \\"sender\\": { \\"name\\": \\"${FROM_NAME}\\", \\"email\\": \\"${FROM_EMAIL}\\" },
                                \\"to\\": [ { \\"email\\": \\"${TO_EMAIL}\\" } ],
                                \\"subject\\": \\"✅ SUCESSO — ${JOB_NAME} #${BUILD_NUMBER}\\",
                                \\"textContent\\": \\"Build OK. Link: ${BUILD_URL}\\",
                                \\"htmlContent\\": \\"<p><strong>Build OK</strong>. Veja: <a href=\\\\\\"${BUILD_URL}\\\\\\">${BUILD_URL}</a></p>\\"
                              }"
                        '''
                    }
                }
            }
        }

        failure {
            // Envia e-mail de FALHA via Brevo (HTTPS)
            withCredentials([string(credentialsId: 'brevo-api-key', variable: 'BREVO_API_KEY')]) {
                script {
                    docker.image('curlimages/curl:8.10.1').inside {
                        sh '''
                            set +x
                            curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \
                              -H "api-key: ${BREVO_API_KEY}" \
                              -H "Content-Type: application/json" \
                              -d "{
                                \\"sender\\": { \\"name\\": \\"${FROM_NAME}\\", \\"email\\": \\"${FROM_EMAIL}\\" },
                                \\"to\\": [ { \\"email\\": \\"${TO_EMAIL}\\" } ],
                                \\"subject\\": \\"❌ FALHA — ${JOB_NAME} #${BUILD_NUMBER}\\",
                                \\"textContent\\": \\"Build falhou. Verifique o console: ${BUILD_URL}\\",
                                \\"htmlContent\\": \\"<p><strong>Build falhou</strong>. Veja o console: <a href=\\\\\\"${BUILD_URL}\\\\\\">${BUILD_URL}</a></p>\\"
                              }"
                        '''
                    }
                }
            }
        }

        always {
            cleanWs()
        }
    }
}