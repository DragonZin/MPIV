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
                    withEnv(['NPM_CONFIG_CACHE=.npm-cache']) {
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

        stage('Spring API - Build & Test') {
            steps {
                dir('api-spring') {
                    withEnv(['MAVEN_CONFIG=.maven-cache']) {
                        sh 'chmod +x mvnw'
                        sh './mvnw -B clean verify'
                    }
                }
            }
        }
    }

    post {
        success {
            // Envia e-mail de SUCESSO via Brevo (HTTPS)
            withCredentials([string(credentialsId: 'brevo-api-key', variable: 'BREVO_API_KEY')]) {
                sh '''
                    set +x
                    curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \
                      -H "api-key: ${BREVO_API_KEY}" \
                      -H "Content-Type: application/json" \
                      -d "{
                        \\\"sender\\\": { \\\"name\\\": \\\"${FROM_NAME}\\\", \\\"email\\\": \\\"${FROM_EMAIL}\\\" },
                        \\\"to\\\": [ { \\\"email\\\": \\\"${TO_EMAIL}\\\" } ],
                        \\\"subject\\\": \\\"✅ SUCESSO — ${JOB_NAME} #${BUILD_NUMBER}\\\",
                        \\\"textContent\\\": \\\"Build OK. Link: ${BUILD_URL}\\\",
                        \\\"htmlContent\\\": \\\"<p><strong>Build OK</strong>. Veja: <a href=\\\\\\\"${BUILD_URL}\\\\\\\">${BUILD_URL}</a></p>\\\"
                      }"
                '''
            }
        }

        failure {
            // Envia e-mail de FALHA via Brevo (HTTPS)
            withCredentials([string(credentialsId: 'brevo-api-key', variable: 'BREVO_API_KEY')]) {
                sh '''
                    set +x
                    curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \
                      -H "api-key: ${BREVO_API_KEY}" \
                      -H "Content-Type: application/json" \
                      -d "{
                        \\\"sender\\\": { \\\"name\\\": \\\"${FROM_NAME}\\\", \\\"email\\\": \\\"${FROM_EMAIL}\\\" },
                        \\\"to\\\": [ { \\\"email\\\": \\\"${TO_EMAIL}\\\" } ],
                        \\\"subject\\\": \\\"❌ FALHA — ${JOB_NAME} #${BUILD_NUMBER}\\\",
                        \\\"textContent\\\": \\\"Build falhou. Verifique o console: ${BUILD_URL}\\\",
                        \\\"htmlContent\\\": \\\"<p><strong>Build falhou</strong>. Veja o console: <a href=\\\\\\\"${BUILD_URL}\\\\\\\">${BUILD_URL}</a></p>\\\"
                      }"
                '''
            }
        }

        always {
            cleanWs()
        }
    }
}
