pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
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
        always {
            cleanWs()
        }
    }
}