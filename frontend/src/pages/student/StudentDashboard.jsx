import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  BookOpen, Clock, Award, LogOut,
  LayoutDashboard, ClipboardList, ArrowRight, Eye
} from 'lucide-react'
import { apiRequest } from '../../services/api'
import { clearAuth, getUser } from '../../services/auth'
import './StudentDashboard.css'

function storeAttemptMeta(attempt, assessment) {
  localStorage.setItem(
    `assessiq_attempt_${attempt.id}`,
    JSON.stringify({
      startedAt: attempt.startedAt,
      durationMinutes:
        assessment?.durationMinutes || attempt.durationMinutes || 60,
      title: assessment?.title || attempt.assessmentTitle || 'Assessment',
      assessmentId: assessment?.id || attempt.assessmentId,
      totalMarks: assessment?.totalMarks ?? attempt.totalMarks,
    })
  )
}

export default function StudentDashboard() {
  const navigate = useNavigate()
  const user = getUser()
  const [assessments, setAssessments] = useState([])
  const [attempts, setAttempts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [startingId, setStartingId] = useState(null)

  useEffect(() => {
    async function load() {
      try {
        const [assessmentData, attemptData] = await Promise.all([
          apiRequest('/assessments'),
          apiRequest('/attempts/mine'),
        ])
        setAssessments(Array.isArray(assessmentData) ? assessmentData : [])
        setAttempts(Array.isArray(attemptData) ? attemptData : [])
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  async function startAssessment(assessment) {
    try {
      setStartingId(assessment.id)
      setError('')

      const attempt = await apiRequest(
        `/assessments/${assessment.id}/start`,
        { method: 'POST' }
      )

      const attemptId = attempt.id ?? attempt.attemptId

      if (!attemptId) {
        throw new Error('Attempt ID missing from server response')
      }

      storeAttemptMeta(attempt, assessment)

      navigate(`/student/exam/${attemptId}`, {
        state: { assessment, attempt },
      })
    } catch (err) {
      setError(err.message)
    } finally {
      setStartingId(null)
    }
  }

  function logout() {
    clearAuth()
    navigate('/login')
  }

  const submittedByAssessment = new Set(
    attempts
      .filter((a) => a.status === 'SUBMITTED')
      .map((a) => a.assessmentId)
  )

  const inProgressByAssessment = new Map(
    attempts
      .filter((a) => a.status === 'IN_PROGRESS')
      .map((a) => [a.assessmentId, a])
  )

  const published = assessments.filter((a) => a.status === 'PUBLISHED')
  const available = published.filter(
    (a) => !submittedByAssessment.has(a.id)
  )
  const history = attempts
    .filter((a) => a.status === 'SUBMITTED')
    .slice()
    .sort((a, b) => String(b.submittedAt || '').localeCompare(String(a.submittedAt || '')))

  return (
    <div className="student-layout">
      <aside className="student-sidebar">
        <div className="student-logo">
          <span>A</span>
          <h2>AssessIQ</h2>
        </div>

        <nav>
          <a className="active">
            <LayoutDashboard size={19} />
            Dashboard
          </a>
          <a href="#assessments">
            <ClipboardList size={19} />
            My Assessments
          </a>
          <a href="#history">
            <Award size={19} />
            Results
          </a>
        </nav>

        <button className="logout-btn" onClick={logout}>
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="student-main">
        <header className="student-header">
          <div>
            <h1>Student Dashboard</h1>
            <p>Manage your assessments and track your learning.</p>
          </div>
          <div className="student-avatar">
            {(user?.fullName || 'S').charAt(0).toUpperCase()}
          </div>
        </header>

        <section className="student-welcome">
          <div>
            <span>STUDENT PORTAL</span>
            <h2>Welcome back{user?.fullName ? `, ${user.fullName.split(' ')[0]}` : ''}!</h2>
            <p>
              Ready to challenge yourself? Continue your learning
              journey with AssessIQ.
            </p>
          </div>
          <BookOpen size={76} strokeWidth={1.3} />
        </section>

        <section className="student-stats">
          <div className="student-stat-card">
            <BookOpen />
            <div>
              <span>Available Assessments</span>
              <h3>{available.length}</h3>
            </div>
          </div>

          <div className="student-stat-card">
            <Award />
            <div>
              <span>Completed</span>
              <h3>{history.length}</h3>
            </div>
          </div>

          <div className="student-stat-card">
            <Clock />
            <div>
              <span>In Progress</span>
              <h3>{inProgressByAssessment.size}</h3>
            </div>
          </div>
        </section>

        <section className="student-assessments" id="assessments">
          <div className="section-heading">
            <div>
              <h2>Available Assessments</h2>
              <p>Start a new quiz or resume an in-progress attempt.</p>
            </div>
            <span>{available.length} available</span>
          </div>

          {error && <div className="student-error">{error}</div>}

          {loading ? (
            <p className="student-message">Loading assessments...</p>
          ) : available.length === 0 ? (
            <div className="student-empty">
              <BookOpen size={35} />
              <h3>No assessments available</h3>
              <p>Published quizzes you have not completed will appear here.</p>
            </div>
          ) : (
            <div className="assessment-grid">
              {available.map((assessment) => {
                const inProgress = inProgressByAssessment.get(assessment.id)
                return (
                  <article className="assessment-card" key={assessment.id}>
                    <div className="assessment-card-top">
                      <div className="assessment-icon">
                        <ClipboardList />
                      </div>
                      <span className="published-badge">
                        {inProgress ? 'In Progress' : 'Published'}
                      </span>
                    </div>

                    <h3>{assessment.title}</h3>
                    <p>{assessment.description || 'Assessment'}</p>

                    <div className="assessment-details">
                      <span>
                        <Clock size={16} />
                        {assessment.durationMinutes} minutes
                      </span>
                      <span>
                        <Award size={16} />
                        {assessment.totalMarks} marks
                      </span>
                    </div>

                    <button
                      className="start-assessment-btn"
                      onClick={() => startAssessment(assessment)}
                      disabled={startingId !== null}
                    >
                      {startingId === assessment.id
                        ? 'Starting...'
                        : inProgress
                          ? 'Resume Assessment'
                          : 'Start Assessment'}
                      <ArrowRight size={17} />
                    </button>
                  </article>
                )
              })}
            </div>
          )}
        </section>

        <section className="student-assessments" id="history">
          <div className="section-heading">
            <div>
              <h2>Examination History</h2>
              <p>Review scores from completed assessments.</p>
            </div>
            <span>{history.length} completed</span>
          </div>

          {loading ? (
            <p className="student-message">Loading results...</p>
          ) : history.length === 0 ? (
            <div className="student-empty">
              <Award size={35} />
              <h3>No results yet</h3>
              <p>Completed quizzes will show here with your scores.</p>
            </div>
          ) : (
            <div className="assessment-grid">
              {history.map((item) => (
                <article className="assessment-card" key={item.attemptId}>
                  <div className="assessment-card-top">
                    <div className="assessment-icon">
                      <Award />
                    </div>
                    <span className="published-badge">Submitted</span>
                  </div>

                  <h3>{item.assessmentTitle}</h3>
                  <p>
                    Score {item.score ?? 0} / {item.totalMarks} ·{' '}
                    {Number(item.percentage || 0).toFixed(1)}%
                  </p>

                  <div className="assessment-details">
                    <span>
                      <Clock size={16} />
                      {item.submittedAt
                        ? new Date(item.submittedAt).toLocaleString()
                        : '—'}
                    </span>
                  </div>

                  <button
                    className="start-assessment-btn"
                    onClick={() =>
                      navigate(`/student/exam/${item.attemptId}`, {
                        state: { viewResultOnly: true },
                      })
                    }
                  >
                    View Result
                    <Eye size={17} />
                  </button>
                </article>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  )
}
