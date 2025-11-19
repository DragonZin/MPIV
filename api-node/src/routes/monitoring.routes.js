const { Router } = require('express')
const controller = require('../controllers/monitoring.controller')

const router = Router()

router.post('/iot-readings', controller.ingestReading)

module.exports = router
