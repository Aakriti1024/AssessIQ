
import { useEffect, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, Plus, Send } from 'lucide-react'
import { apiRequest } from '../../services/api'
import './ManageAssessment.css'

export default function ManageAssessment() {
  const { assessmentId } = useParams()
  const navigate = useNavigate()
  const location = useLocation()

  const [assessment, setAssessment] = useState(null)
  const [questions, setQuestions] = useState([])
  const [attachedIds, setAttachedIds] = useState([])
  const [selectedIds, setSelectedIds] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(location.state?.message || '')

  useEffect(() => {
    async function load() {
      try {
        const [assessmentData, questionData] = await Promise.all([
          apiRequest('/assessments'),
          apiRequest('/questions')
        ])

        const current = assessmentData.find(
          a => String(a.id) === String(assessmentId)
        )

        if (!current) throw new Error('Assessment not found.')

        setAssessment(current)
        setQuestions(Array.isArray(questionData) ? questionData : [])

        const existing = await apiRequest(
          `/assessments/${assessmentId}/questions`
        )

        setAttachedIds(
          existing.map(q => q.questionId ?? q.id)
        )
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [assessmentId])

  function toggleQuestion(id) {
    setSelectedIds(previous =>
      previous.includes(id)
        ? previous.filter(value => value !== id)
        : [...previous, id]
    )
  }

  async function attachQuestions() {
    if (selectedIds.length === 0) return

    setSaving(true)
    setError('')
    setSuccess('')

    try {
      let nextOrder = attachedIds.length + 1

      for (const questionId of selectedIds) {
        await apiRequest(
          `/assessments/${assessmentId}/questions`,
          {
            method: 'POST',
            body: JSON.stringify({
              questionId,
              questionOrder: nextOrder++
            })
          }
        )
      }

      setAttachedIds(previous => [...previous, ...selectedIds])
      setSelectedIds([])
      setSuccess('Questions attached successfully!')
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  async function publishAssessment() {
    if (attachedIds.length === 0) {
      setError('Attach at least one question before publishing.')
      return
    }

    setSaving(true)
    setError('')

    try {
      await apiRequest(
        `/assessments/${assessmentId}/publish`,
        { method: 'PATCH' }
      )

      setAssessment(previous => ({
        ...previous,
        status: 'PUBLISHED'
      }))

      setSuccess('Assessment published successfully!')
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <div className="ma-loading">Loading assessment...</div>
  }

  if (!assessment) {
    return <div className="ma-loading">{error}</div>
  }

  const availableQuestions = questions.filter(
    q => !attachedIds.includes(q.id)
  )

  return (
    <div className="ma-page">
      <header className="ma-header">
        <button onClick={() => navigate('/teacher')}>
          <ArrowLeft size={18} /> Back to Dashboard
        </button>
        <strong>AssessIQ</strong>
      </header>

      <main className="ma-content">
        <div className="ma-title">
          <div>
            <h1>{assessment.title}</h1>
            <p>Manage questions and publication settings.</p>
          </div>

          <span className={`ma-status ${assessment.status.toLowerCase()}`}>
            {assessment.status}
          </span>
        </div>

        {error && <div className="ma-error">{error}</div>}
        {success && <div className="ma-success">{success}</div>}

        <section className="ma-summary">
          <div>
            <span>Duration</span>
            <strong>{assessment.durationMinutes} minutes</strong>
          </div>
          <div>
            <span>Attached Questions</span>
            <strong>{attachedIds.length}</strong>
          </div>
          <div>
            <span>Status</span>
            <strong>{assessment.status}</strong>
          </div>
        </section>

        <section className="ma-section">
          <h2>Question Bank</h2>
          <p>Select questions to include in this assessment.</p>

          {availableQuestions.map(q => (
            <label className="ma-question" key={q.id}>
              <input
                type="checkbox"
                checked={selectedIds.includes(q.id)}
                onChange={() => toggleQuestion(q.id)}
                disabled={assessment.status === 'PUBLISHED'}
              />

              <div>
                <strong>{q.questionText}</strong>
                <small>
                  {q.difficulty} · {q.marks} marks
                </small>
              </div>
            </label>
          ))}

          {availableQuestions.length === 0 && (
            <p>No more questions available to attach.</p>
          )}

          {assessment.status !== 'PUBLISHED' && (
            <button
              className="ma-primary"
              onClick={attachQuestions}
              disabled={saving || selectedIds.length === 0}
            >
              <Plus size={18} />
              Attach Selected Questions ({selectedIds.length})
            </button>
          )}
        </section>

        <section className="ma-section">
          <h2>Publish Assessment</h2>
          <p>
            Once published, students can access this assessment
            during its scheduled availability period.
          </p>

          <button
            className="ma-publish"
            onClick={publishAssessment}
            disabled={saving || assessment.status === 'PUBLISHED'}
          >
            <Send size={18} />
            {assessment.status === 'PUBLISHED'
              ? 'Already Published'
              : 'Publish Assessment'}
          </button>
        </section>
      </main>
    </div>
  )
}
