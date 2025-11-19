require('dotenv').config()
require('express-async-errors')
const express = require('express')
const cors = require('cors')

const grazingSessionRoutes = require('./routes/grazingSession.routes')
const monitoringRoutes = require('./routes/monitoring.routes')

const app = express()

app.use(cors())
app.use(express.json())

app.get('/health', (_req, res) => {
  res.json({ status: 'ok' })
})

app.use('/api/grazing-sessions', grazingSessionRoutes)
app.use('/api/monitoring', monitoringRoutes)

app.use((err, _req, res, _next) => {
  if (err.name === 'ValidationError') {
    return res.status(400).json({ message: err.message, errors: err.errors })
  }
  if (err.name === 'CastError') {
    return res.status(400).json({ message: 'Dados inválidos fornecidos para a operação', details: err.message })
  }

  if (err.code === 11000) {
    return res.status(409).json({ message: 'Já existe uma sessão de pastejo com os mesmos dados únicos', details: err.keyValue })
  }
  console.error('Erro inesperado', err)
  res.status(500).json({ message: 'Erro interno do servidor' })
})

module.exports = app
