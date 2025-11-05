pipeline {
    agent none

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
            agent {
                docker {
                    image 'node:20-bullseye'
                    args '-u root:root'
                    reuseNode true
                }
            }
            environment {
                NPM_CONFIG_CACHE = '/tmp/npm-cache'
            }
            steps {
                dir('api-node') {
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

        stage('Spring API - Build & Test') {
            agent {
                docker {
                    image 'maven:3.9.6-eclipse-temurin-17'
                    args '-u root:root'
                    reuseNode true
                }
            }
            environment {
                MAVEN_CONFIG = '/tmp/maven-cache'
            }
            steps {
                dir('api-spring') {
                    sh 'chmod +x mvnw'
                    sh './mvnw -B clean verify'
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