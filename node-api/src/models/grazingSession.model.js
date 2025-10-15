const mongoose = require('mongoose')

const grazingSessionSchema = new mongoose.Schema(
  {
    pastureName: {
      type: String,
      required: true,
      trim: true,
      minlength: [3, 'O nome da pastagem deve ter pelo menos 3 caracteres']
    },
    herdSize: {
      type: Number,
      required: true,
      min: [1, 'O tamanho do rebanho deve ser maior que zero']
    },
    startDate: {
      type: Date,
      required: true
    },
    endDate: {
      type: Date,
      required: true,
      validate: {
        validator: function (value) {
          return !this.startDate || value >= this.startDate
        },
        message: 'A data de término deve ser posterior à data de início'
      }
    },
    averageVegetationIndex: {
      type: Number,
      min: [0, 'O índice vegetativo médio não pode ser negativo'],
      max: [1, 'O índice vegetativo médio deve estar normalizado entre 0 e 1']
    },
    notes: {
      type: String,
      trim: true,
      maxlength: [1000, 'As observações devem ter no máximo 1000 caracteres']
    }
  },
  {
    timestamps: true
  }
)

module.exports = mongoose.model('GrazingSession', grazingSessionSchema)
