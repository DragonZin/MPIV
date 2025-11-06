@Library('') _

import groovy.json.JsonOutput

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

    stage('Prepare metadata') {
      steps {
        script {
          // Branch + commit (curto) + autor
          env.GIT_BRANCH = sh(script: "git rev-parse --abbrev-ref HEAD", returnStdout: true).trim()
          env.GIT_COMMIT = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
          env.GIT_AUTHOR = sh(script: "git --no-pager show -s --format='%an' ${GIT_COMMIT}", returnStdout: true).trim()
          env.GIT_EMAIL  = sh(script: "git --no-pager show -s --format='%ae' ${GIT_COMMIT}", returnStdout: true).trim()

          // Duração, agente e horários
          def durMs = currentBuild.duration ?: 0
          env.BUILD_DURATION_HUMAN = durMs ? org.jenkinsci.plugins.duration.DurationUtil.getDurationString(durMs) : '—'
          env.EXECUTOR_NODE = env.NODE_NAME ?: '—'
          env.BUILD_START = new Date(currentBuild.startTimeInMillis).format("yyyy-MM-dd HH:mm:ss")
          env.BUILD_END   = new Date().format("yyyy-MM-dd HH:mm:ss")

          // Últimas mudanças (até 10)
          def changes = []
          try {
            for (cs in currentBuild.changeSets) {
              for (entry in cs.items) {
                changes << [
                  author : entry.author?.fullName ?: 'unknown',
                  msg    : entry.msg?.trim() ?: '',
                  id     : entry.commitId?.take(8) ?: ''
                ]
              }
            }
          } catch (ignored) { }
          if (changes.isEmpty()) {
            env.CHANGES_HTML = "<p style='margin:0;color:#666'>Sem mudanças detectadas.</p>"
          } else {
            def limited = changes.take(10)
            def list = limited.collect { c ->
              def msgSafe = c.msg.replaceAll('<','&lt;').replaceAll('>','&gt;')
              "<li style='margin:6px 0'><code>${c.id}</code> — <strong>${c.author}</strong><br/><span style='color:#444'>${msgSafe}</span></li>"
            }.join('')
            env.CHANGES_HTML = "<ul style='padding-left:18px;margin:8px 0 0 0'>${list}</ul>"
          }

          // Descrição curtinha no build
          currentBuild.description = "${env.GIT_BRANCH} @ ${env.GIT_COMMIT}"
        }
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
        script {
          def primaryColor = "#16a34a"  // verde
          def emoji = "✅"
          def subject = "${emoji} SUCESSO — ${env.JOB_NAME} #${env.BUILD_NUMBER}"

          def html = """
          <div style="font-family:Inter,Segoe UI,Arial,sans-serif;background:#0b0b0b;padding:24px;color:#e5e7eb">
            <div style="max-width:720px;margin:0 auto;background:#111827;border:1px solid #27272a;border-radius:12px;overflow:hidden">
              <div style="background:${primaryColor};padding:18px 20px">
                <h1 style="margin:0;font-size:20px;line-height:1.2;color:#fff">${emoji} Build Concluído com Sucesso</h1>
                <p style="margin:6px 0 0 0;color:#eaf7ec">${env.JOB_NAME} — #${env.BUILD_NUMBER}</p>
              </div>

              <div style="padding:20px">
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px">
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Branch</div>
                    <div style="font-weight:600">${env.GIT_BRANCH}</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Commit</div>
                    <div style="font-weight:600"><code>${env.GIT_COMMIT}</code></div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Autor</div>
                    <div style="font-weight:600">${env.GIT_AUTHOR} &lt;${env.GIT_EMAIL}&gt;</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Duração</div>
                    <div style="font-weight:600">${env.BUILD_DURATION_HUMAN}</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Agente</div>
                    <div style="font-weight:600">${env.EXECUTOR_NODE}</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Período</div>
                    <div style="font-weight:600">${env.BUILD_START} → ${env.BUILD_END}</div>
                  </div>
                </div>

                <div style="margin-top:18px">
                  <div style="color:#9ca3af;font-size:12px;margin-bottom:6px">Últimas mudanças</div>
                  ${env.CHANGES_HTML}
                </div>

                <div style="margin-top:22px">
                  <a href="${env.BUILD_URL}"
                     style="display:inline-block;background:${primaryColor};color:#111827;text-decoration:none;padding:10px 14px;border-radius:8px;font-weight:700">
                    Abrir Build
                  </a>
                  <a href="${env.BUILD_URL}console"
                     style="display:inline-block;margin-left:10px;background:#e5e7eb;color:#111827;text-decoration:none;padding:10px 14px;border-radius:8px;font-weight:700">
                    Ver Console
                  </a>
                </div>
              </div>
            </div>
            <p style="max-width:720px;margin:12px auto 0;color:#9ca3af;font-size:12px">Enviado por Jenkins • Notifier</p>
          </div>
          """.stripIndent()

          def payload = [
            sender     : [name: env.FROM_NAME, email: env.FROM_EMAIL],
            to         : [[email: env.TO_EMAIL]],
            subject    : subject,
            htmlContent: html
          ]

          writeFile file: 'brevo_payload.json', text: JsonOutput.toJson(payload)

          sh """
            set +x
            curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \\
              -H "api-key: ${BREVO_API_KEY}" \\
              -H "Content-Type: application/json" \\
              --data @brevo_payload.json
          """
        }
      }
    }

    failure {
      withCredentials([string(credentialsId: 'brevo-api-key', variable: 'BREVO_API_KEY')]) {
        script {
          def primaryColor = "#dc2626"  // vermelho
          def emoji = "❌"
          def subject = "${emoji} FALHA — ${env.JOB_NAME} #${env.BUILD_NUMBER}"

          def html = """
          <div style="font-family:Inter,Segoe UI,Arial,sans-serif;background:#0b0b0b;padding:24px;color:#e5e7eb">
            <div style="max-width:720px;margin:0 auto;background:#111827;border:1px solid #27272a;border-radius:12px;overflow:hidden">
              <div style="background:${primaryColor};padding:18px 20px">
                <h1 style="margin:0;font-size:20px;line-height:1.2;color:#fff">${emoji} Build Falhou</h1>
                <p style="margin:6px 0 0 0;color:#fee2e2">${env.JOB_NAME} — #${env.BUILD_NUMBER}</p>
              </div>

              <div style="padding:20px">
                <p style="margin:0 0 12px;color:#fca5a5">Algo quebrou durante a execução do pipeline.</p>

                <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px">
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Branch</div>
                    <div style="font-weight:600">${env.GIT_BRANCH}</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Commit</div>
                    <div style="font-weight:600"><code>${env.GIT_COMMIT}</code></div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Autor</div>
                    <div style="font-weight:600">${env.GIT_AUTHOR} &lt;${env.GIT_EMAIL}&gt;</div>
                  </div>
                  <div style="background:#0f172a;border:1px solid #1f2937;border-radius:10px;padding:12px">
                    <div style="color:#9ca3af;font-size:12px">Duração até a falha</div>
                    <div style="font-weight:600">${env.BUILD_DURATION_HUMAN}</div>
                  </div>
                </div>

                <div style="margin-top:18px">
                  <div style="color:#9ca3af;font-size:12px;margin-bottom:6px">Últimas mudanças</div>
                  ${env.CHANGES_HTML}
                </div>

                <div style="margin-top:22px">
                  <a href="${env.BUILD_URL}console"
                     style="display:inline-block;background:${primaryColor};color:#111827;text-decoration:none;padding:10px 14px;border-radius:8px;font-weight:700">
                    Ver Console (logs)
                  </a>
                  <a href="${env.BUILD_URL}"
                     style="display:inline-block;margin-left:10px;background:#e5e7eb;color:#111827;text-decoration:none;padding:10px 14px;border-radius:8px;font-weight:700">
                    Abrir Build
                  </a>
                </div>
              </div>
            </div>
            <p style="max-width:720px;margin:12px auto 0;color:#9ca3af;font-size:12px">Enviado por Jenkins • Notifier</p>
          </div>
          """.stripIndent()

          def payload = [
            sender     : [name: env.FROM_NAME, email: env.FROM_EMAIL],
            to         : [[email: env.TO_EMAIL]],
            subject    : subject,
            htmlContent: html
          ]

          writeFile file: 'brevo_payload.json', text: JsonOutput.toJson(payload)

          sh """
            set +x
            curl -sS -X POST "https://api.brevo.com/v3/smtp/email" \\
              -H "api-key: ${BREVO_API_KEY}" \\
              -H "Content-Type: application/json" \\
              --data @brevo_payload.json
          """
        }
      }
    }

    always {
      cleanWs()
    }
  }
}