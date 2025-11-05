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
                    sh '''
                        set -euo pipefail

                        NODE_DIR="${PWD}/.ci-tools/node"
                        NODE_BIN="$NODE_DIR/bin"

                        if [ -x "$NODE_BIN/node" ]; then
                            export PATH="$NODE_BIN:$PATH"
                        fi

                        if ! command -v node >/dev/null 2>&1; then
                            echo "Node.js not found. Installing locally into $NODE_DIR"
                            mkdir -p "$NODE_DIR"
                            NODE_VERSION="20.18.0"
                            curl -fsSL "https://nodejs.org/dist/v${NODE_VERSION}/node-v${NODE_VERSION}-linux-x64.tar.xz" -o node.tar.xz
                            tar -xf node.tar.xz -C "$NODE_DIR" --strip-components=1
                            rm -f node.tar.xz
                            export PATH="$NODE_BIN:$PATH"
                        fi
                        export NPM_CONFIG_CACHE="${PWD}/.npm-cache"

                        if [ -f package-lock.json ] || [ -f npm-shrinkwrap.json ]; then
                            npm ci
                        else
                            npm install
                        fi

                        npm run lint
                    '''
                }
            }
        }

        stage('Spring API - Build & Test') {
            steps {
                dir('api-spring') {
                    sh '''
                        set -euo pipefail

                        JAVA_DIR="${PWD}/.ci-tools/java"
                        JAVA_BIN="$JAVA_DIR/bin"

                        if [ -x "$JAVA_BIN/java" ]; then
                            export JAVA_HOME="$JAVA_DIR"
                            export PATH="$JAVA_BIN:$PATH"
                        fi

                        if ! command -v java >/dev/null 2>&1; then
                            echo "Java not found. Installing Temurin 17 locally into $JAVA_DIR"
                            mkdir -p "$JAVA_DIR"
                            JDK_VERSION="17.0.12"
                            JDK_BASE="https://github.com/adoptium/temurin17-binaries/releases/download/jdk-${JDK_VERSION}%2B7"
                            JDK_TAR="OpenJDK17U-jdk_x64_linux_hotspot_${JDK_VERSION}_7.tar.gz"
                            curl -fsSL "$JDK_BASE/$JDK_TAR" -o java.tar.gz
                            tar -xzf java.tar.gz -C "$JAVA_DIR" --strip-components=1
                            rm -f java.tar.gz
                            export JAVA_HOME="$JAVA_DIR"
                            export PATH="$JAVA_BIN:$PATH"
                        fi
                        export MAVEN_CONFIG="${PWD}/.maven-cache"

                        chmod +x mvnw
                        ./mvnw -B clean verify
                    '''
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
