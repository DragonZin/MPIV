const amqp = require('amqplib')

const RABBITMQ_URI = process.env.RABBITMQ_URI || 'amqp://guest:guest@localhost:5672'
const ALERT_QUEUE = process.env.RABBITMQ_ALERT_QUEUE || 'mpiv.alerts'

let connection
let channel
let connectionPromise

const ensureConnection = async () => {
  if (channel) {
    return channel
  }

  if (connectionPromise) {
    return connectionPromise
  }

  connectionPromise = (async () => {
    const conn = await amqp.connect(RABBITMQ_URI)
    connection = conn

    conn.on('error', err => {
      console.error('[RabbitMQ] Erro na conexao', err.message)
    })

    conn.on('close', () => {
      console.warn('[RabbitMQ] Conexao encerrada, tentando reconectar...')
      connection = undefined
      channel = undefined
      connectionPromise = undefined
      setTimeout(() => {
        ensureConnection().catch(connectErr => {
          console.error('[RabbitMQ] Falha ao reconectar', connectErr.message)
        })
      }, 5000)
    })

    const ch = await conn.createChannel()
    await ch.assertQueue(ALERT_QUEUE, { durable: true })
    channel = ch
    console.log(`[RabbitMQ] Conectado em ${RABBITMQ_URI} com fila ${ALERT_QUEUE}`)
    return ch
  })()

  try {
    await connectionPromise
  } catch (error) {
    connectionPromise = undefined
    throw error
  }

  return channel
}

const connectRabbitMQ = async () => {
  try {
    await ensureConnection()
  } catch (error) {
    console.error('[RabbitMQ] Nao foi possivel conectar ao broker', error.message)
    throw error
  }
}

const publishAlert = async alertPayload => {
  const ch = await ensureConnection()
  const payload = Buffer.from(
    JSON.stringify({
      ...alertPayload,
      sentAt: new Date().toISOString()
    })
  )

  const wasQueued = ch.sendToQueue(ALERT_QUEUE, payload, {
    contentType: 'application/json',
    persistent: true
  })

  if (!wasQueued) {
    console.warn('[RabbitMQ] Buffer cheio ao enviar alerta, aguardando drenagem...')
  }

  return wasQueued
}

module.exports = {
  connectRabbitMQ,
  publishAlert
}
