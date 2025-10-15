require('dotenv').config()
require('express-async-errors')
const express = require('express')
const cors = require('cors')

const grazingSessionRoutes = require('./routes/grazingSession.routes')

const app = express()

app.use(cors())
app.use(express.json())

app.get('/health', (_req, res) => {
  res.json({ status: 'ok' })
})

app.use('/api/grazing-sessions', grazingSessionRoutes)

app.use((err, _req, res, _next) => {
  if (err.name === 'ValidationError') {
    return res.status(400).json({ message: err.message, errors: err.errors })
  }
  console.error('Erro inesperado', err)
  res.status(500).json({ message: 'Erro interno do servidor' })
})

module.exports = app
