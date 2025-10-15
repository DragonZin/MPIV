const mongoose = require('mongoose')

const connectToDatabase = async () => {
  const uri = process.env.MONGODB_URI || 'mongodb://localhost:27017/pasture-monitoring'
  try {
    await mongoose.connect(uri, {
      serverSelectionTimeoutMS: 5000
    })
    console.log(`MongoDB conectado com sucesso em ${uri}`)
  } catch (error) {
    console.error('Erro ao conectar ao MongoDB', error)
    process.exit(1)
  }
}

module.exports = connectToDatabase
