pipeline {
  agent any

  options {
    skipDefaultCheckout(true)
    timestamps()
  }

  environment {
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

    stage('Node API') {
      steps {
        script {
          def apiNodePipeline = load('api-node/Jenkinsfile')
          apiNodePipeline.run()
        }
      }
    }

    stage('Spring API') {
      steps {
        script {
          def apiSpringPipeline = load('api-spring/Jenkinsfile')
          apiSpringPipeline.run()
        }
      }
    }
  }

  post {
    success {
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
