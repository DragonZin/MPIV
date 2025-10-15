const { Router } = require('express')
const controller = require('../controllers/grazingSession.controller')

const router = Router()

router.post('/', controller.createSession)
router.get('/', controller.listSessions)
router.get('/:id', controller.getSessionById)
router.put('/:id', controller.updateSession)
router.delete('/:id', controller.deleteSession)

module.exports = router
