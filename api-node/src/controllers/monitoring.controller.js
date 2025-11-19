const { publishAlert } = require('../messaging/rabbitmq')

const HIGH_TEMPERATURE_THRESHOLD = Number(process.env.ALERT_MAX_TEMPERATURE || 34)
const LOW_HUMIDITY_THRESHOLD = Number(process.env.ALERT_MIN_HUMIDITY || 30)
const LOW_VEGETATION_INDEX_THRESHOLD = Number(process.env.ALERT_MIN_VEGETATION_INDEX || 0.35)

const parseOptionalNumber = value => {
  if (value === undefined || value === null) {
    return undefined
  }

  const parsed = Number(value)
  return Number.isNaN(parsed) ? undefined : parsed
}

const ingestReading = async (req, res) => {
  const {
    pastureName,
    deviceId,
    location,
    vegetationIndex,
    temperature,
    humidity,
    notes
  } = req.body

  if (!pastureName || !deviceId) {
    return res.status(400).json({
      message: 'Os campos pastureName e deviceId sao obrigatorios.'
    })
  }

  const parsedTemperature = parseOptionalNumber(temperature)
  const parsedHumidity = parseOptionalNumber(humidity)
  const parsedVegetationIndex = parseOptionalNumber(vegetationIndex)

  if (temperature !== undefined && parsedTemperature === undefined) {
    return res.status(400).json({
      message: 'Temperature deve ser um numero valido.'
    })
  }

  if (humidity !== undefined && parsedHumidity === undefined) {
    return res.status(400).json({
      message: 'Humidity deve ser um numero valido.'
    })
  }

  if (vegetationIndex !== undefined && parsedVegetationIndex === undefined) {
    return res.status(400).json({
      message: 'VegetationIndex deve ser um numero entre 0 e 1.'
    })
  }

  const reading = {
    pastureName,
    deviceId,
    location,
    vegetationIndex: parsedVegetationIndex,
    temperature: parsedTemperature,
    humidity: parsedHumidity,
    notes,
    collectedAt: req.body.collectedAt || new Date().toISOString()
  }

  const triggers = []

  if (
    typeof parsedTemperature === 'number' &&
    parsedTemperature >= HIGH_TEMPERATURE_THRESHOLD
  ) {
    triggers.push({
      type: 'HIGH_TEMPERATURE',
      threshold: HIGH_TEMPERATURE_THRESHOLD,
      value: parsedTemperature
    })
  }

  if (
    typeof parsedHumidity === 'number' &&
    parsedHumidity <= LOW_HUMIDITY_THRESHOLD
  ) {
    triggers.push({
      type: 'LOW_HUMIDITY',
      threshold: LOW_HUMIDITY_THRESHOLD,
      value: parsedHumidity
    })
  }

  if (
    typeof parsedVegetationIndex === 'number' &&
    parsedVegetationIndex <= LOW_VEGETATION_INDEX_THRESHOLD
  ) {
    triggers.push({
      type: 'LOW_VEGETATION_INDEX',
      threshold: LOW_VEGETATION_INDEX_THRESHOLD,
      value: parsedVegetationIndex
    })
  }

  if (triggers.length > 0) {
    try {
      await publishAlert({
        event: 'PASTURE_ENVIRONMENT_ALERT',
        pastureName,
        deviceId,
        location,
        triggers,
        reading
      })
    } catch (error) {
      return res.status(502).json({
        message: 'Nao foi possivel enviar o alerta para o broker de mensagens.',
        details: error.message
      })
    }
  }

  return res.status(201).json({
    message:
      triggers.length > 0
        ? 'Leitura registrada e alerta publicado.'
        : 'Leitura registrada sem necessidade de alerta.',
    triggers,
    reading
  })
}

module.exports = {
  ingestReading
}
