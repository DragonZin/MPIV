const GrazingSession = require('../models/grazingSession.model')

const createSession = async (req, res) => {
  const session = await GrazingSession.create(req.body)
  res.status(201).json(session)
}

const listSessions = async (_req, res) => {
  const sessions = await GrazingSession.find().sort({ startDate: -1 })
  res.json(sessions)
}

const getSessionById = async (req, res) => {
  const { id } = req.params
  const session = await GrazingSession.findById(id)
  if (!session) {
    return res.status(404).json({ message: 'Sessão de pastejo não encontrada' })
  }
  res.json(session)
}

const updateSession = async (req, res) => {
  const { id } = req.params
  const session = await GrazingSession.findByIdAndUpdate(id, req.body, {
    new: true,
    runValidators: true
  })
  if (!session) {
    return res.status(404).json({ message: 'Sessão de pastejo não encontrada' })
  }
  res.json(session)
}

const deleteSession = async (req, res) => {
  const { id } = req.params
  const session = await GrazingSession.findByIdAndDelete(id)
  if (!session) {
    return res.status(404).json({ message: 'Sessão de pastejo não encontrada' })
  }
  res.status(204).send()
}

module.exports = {
  createSession,
  listSessions,
  getSessionById,
  updateSession,
  deleteSession
}
