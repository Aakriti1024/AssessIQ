
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowLeft, ClipboardList } from 'lucide-react'
import { apiRequest } from '../../services/api'
import './CreateAssessment.css'

export default function CreateAssessment() {
  const navigate = useNavigate()

  const [form, setForm] = useState({
    title: '',
    description: '',
    durationMinutes: 30,
    startTime: '',
    endTime: ''
  })

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  function update(field, value) {
    setForm(previous => ({ ...previous, [field]: value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')

    if (form.startTime && form.endTime &&
        new Date(form.endTime) <= new Date(form.startTime)) {
      setError('End time must be after start time.')
      return
    }

    try {
      setLoading(true)

      const result = await apiRequest('/assessments', {
        method: 'POST',
        body: JSON.stringify({
          ...form,
          durationMinutes: Number(form.durationMinutes),
          startTime: form.startTime || null,
          endTime: form.endTime || null
        })
      })

      navigate(`/teacher/assessments/${result.id}`, {
        state: {
          message: `Assessment "${result.title}" created. Attach questions to publish.`
        }
      })
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="create-assessment-page">
      <header className="create-header">
        <button onClick={() => navigate('/teacher')}>
          <ArrowLeft size={18} /> Back to Dashboard
        </button>
        <span>AssessIQ</span>
      </header>

      <main className="create-content">
        <div className="create-heading">
          <ClipboardList size={34} />
          <div>
            <h1>Create Assessment</h1>
            <p>Set up a new assessment for your students.</p>
          </div>
        </div>

        <form className="create-form" onSubmit={handleSubmit}>
          <h2>Assessment Details</h2>

          <label>Assessment Title *</label>
          <input
            required
            maxLength={200}
            placeholder="e.g. Java Programming Assessment"
            value={form.title}
            onChange={e => update('title', e.target.value)}
          />

          <label>Description</label>
          <textarea
            rows={4}
            placeholder="Describe the assessment..."
            value={form.description}
            onChange={e => update('description', e.target.value)}
          />

          <label>Duration (minutes) *</label>
          <input
            type="number"
            min="1"
            required
            value={form.durationMinutes}
            onChange={e => update('durationMinutes', e.target.value)}
          />

          <div className="create-date-grid">
            <div>
              <label>Start Time</label>
              <input
                type="datetime-local"
                value={form.startTime}
                onChange={e => update('startTime', e.target.value)}
              />
            </div>

            <div>
              <label>End Time</label>
              <input
                type="datetime-local"
                value={form.endTime}
                onChange={e => update('endTime', e.target.value)}
              />
            </div>
          </div>

          <p className="create-note">
            Your assessment will initially be saved as a draft.
            You can attach questions and publish it afterward.
          </p>

          {error && <div className="create-error">{error}</div>}

          <button
            className="create-submit"
            type="submit"
            disabled={loading}
          >
            {loading ? 'Creating...' : 'Create Assessment'}
          </button>
        </form>
      </main>
    </div>
  )
}
