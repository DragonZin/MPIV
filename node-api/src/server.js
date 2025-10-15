const app = require('./app')
const connectToDatabase = require('./config/database')

const PORT = process.env.PORT || 4000

const start = async () => {
  await connectToDatabase()
  app.listen(PORT, () => {
    console.log(`Servidor escutando na porta ${PORT}`)
  })
}

start()
