const mongoose = require('mongoose');
const dns = require('dns');

dns.setDefaultResultOrder('ipv4first');

const connectToDatabase = async () => {
  const uri = process.env.MONGODB_URI || process.env.MONGO_URI;

  if (!uri) {
    console.error('Variável MONGODB_URI/MONGO_URI não definida.');
    process.exit(1);
  }

  console.log(`[MongoDB] Tentando conectar em: ${uri}`);

  try {
    await mongoose.connect(uri, {
      serverSelectionTimeoutMS: 20000,
      maxPoolSize: 10,
      dbName: process.env.MONGO_DB || 'mpiv',
    });
    console.log('MongoDB conectado com sucesso!');
  } catch (error) {
    console.error('Erro ao conectar ao MongoDB:');
    console.error(error.message);
    process.exit(1);
  }
};

module.exports = connectToDatabase;
