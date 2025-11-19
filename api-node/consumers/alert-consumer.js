const path = require('path')
const amqp = require('amqplib')
require('dotenv').config({ path: path.resolve(__dirname, '..', '.env') })

const queue = process.env.RABBITMQ_ALERT_QUEUE || 'mpiv.alerts'
const uri = process.env.RABBITMQ_URI || 'amqp://guest:guest@localhost:5672'

const run = async () => {
  const connection = await amqp.connect(uri)
  const channel = await connection.createChannel()
  await channel.assertQueue(queue, { durable: true })

  console.log(`[AlertConsumer] Aguardando mensagens em ${queue}. Pressione CTRL+C para sair.`)

  channel.consume(
    queue,
    msg => {
      if (!msg) {
        return
      }

      try {
        const alert = JSON.parse(msg.content.toString())
        console.log('\n================ ALERTA RECEBIDO ================')
        console.log(`Evento: ${alert.event}`)
        console.log(`Pastagem: ${alert.pastureName}`)
        console.log(`Dispositivo: ${alert.deviceId}`)
        console.log('Gatilhos:')
        alert.triggers.forEach(trigger => {
          console.log(
            ` - ${trigger.type}: valor ${trigger.value} | limite ${trigger.threshold}`
          )
        })
        console.log('Leitura recebida:', JSON.stringify(alert.reading, null, 2))
        console.log('=================================================\n')
      } catch (error) {
        console.error('[AlertConsumer] Falha ao processar mensagem recebida', error)
      }

      channel.ack(msg)
    },
    {
      noAck: false
    }
  )
}

run().catch(error => {
  console.error('[AlertConsumer] Erro fatal', error)
  process.exit(1)
})
