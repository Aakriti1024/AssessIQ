import { useCallback, useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import {
  Clock, ChevronRight, CheckCircle2, AlertCircle,
  Send, BookOpen, LogOut, XCircle, CircleHelp
} from 'lucide-react'
import { apiRequest } from '../../services/api'
import { clearAuth } from '../../services/auth'
import './ExamPage.css'

function readAttemptMeta(attemptId) {
  try {
    const raw = localStorage.getItem(`assessiq_attempt_${attemptId}`)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

function computeSecondsLeft(meta, fallbackMinutes) {
  const durationMinutes = meta?.durationMinutes || fallbackMinutes || 60
  if (!meta?.startedAt) {
    return durationMinutes * 60
  }

  const startedMs = new Date(meta.startedAt).getTime()
  if (Number.isNaN(startedMs)) {
    return durationMinutes * 60
  }

  const endsAt = startedMs + durationMinutes * 60 * 1000
  return Math.max(0, Math.floor((endsAt - Date.now()) / 1000))
}

export default function ExamPage() {
  const { attemptId } = useParams()
  const location = useLocation()
  const navigate = useNavigate()

  const viewResultOnly = Boolean(location.state?.viewResultOnly)
  const assessment = location.state?.assessment
  const attemptFromNav = location.state?.attempt
  const meta = readAttemptMeta(attemptId)

  const title =
    assessment?.title || meta?.title || 'Online Assessment'
  const duration =
    assessment?.durationMinutes || meta?.durationMinutes || 60

  const [question, setQuestion] = useState(null)
  const [selectedOption, setSelectedOption] = useState(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [answeredCount, setAnsweredCount] = useState(0)
  const [secondsLeft, setSecondsLeft] = useState(() =>
    computeSecondsLeft(
      attemptFromNav
        ? {
            startedAt: attemptFromNav.startedAt,
            durationMinutes: duration,
          }
        : meta,
      duration
    )
  )
  const [result, setResult] = useState(null)

  const finishingRef = useRef(false)

  const finishExam = useCallback(async () => {
    if (finishingRef.current) return

    finishingRef.current = true
    setSubmitting(true)
    setError('')

    try {
      await apiRequest(`/attempts/${attemptId}/submit`, {
        method: 'POST',
      })

      const finalResult = await apiRequest(
        `/attempts/${attemptId}/result`
      )

      setResult(finalResult)
      setQuestion(null)
      localStorage.removeItem(`assessiq_attempt_${attemptId}`)
    } catch (err) {
      setError(err.message)
      finishingRef.current = false
    } finally {
      setSubmitting(false)
    }
  }, [attemptId])

  const loadNextQuestion = useCallback(async () => {
    try {
      setLoading(true)
      setError('')
      setSelectedOption(null)

      const data = await apiRequest(
        `/attempts/${attemptId}/next-question`
      )

      if (data.completed) {
        await finishExam()
        return
      }

      setQuestion(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }, [attemptId, finishExam])

  const bootstrappedRef = useRef(false)

  useEffect(() => {
    if (bootstrappedRef.current) return
    bootstrappedRef.current = true

    async function bootstrap() {
      if (viewResultOnly) {
        try {
          setLoading(true)
          const finalResult = await apiRequest(
            `/attempts/${attemptId}/result`
          )
          setResult(finalResult)
        } catch (err) {
          setError(err.message)
        } finally {
          setLoading(false)
        }
        return
      }

      if (attemptFromNav?.startedAt) {
        localStorage.setItem(
          `assessiq_attempt_${attemptId}`,
          JSON.stringify({
            startedAt: attemptFromNav.startedAt,
            durationMinutes: duration,
            title,
            assessmentId: assessment?.id || attemptFromNav.assessmentId,
            totalMarks: assessment?.totalMarks,
          })
        )
      }

      setSecondsLeft(
        computeSecondsLeft(readAttemptMeta(attemptId) || {
          startedAt: attemptFromNav?.startedAt,
          durationMinutes: duration,
        }, duration)
      )

      await loadNextQuestion()
    }

    bootstrap()
  }, [
    attemptId,
    viewResultOnly,
    loadNextQuestion,
    attemptFromNav,
    duration,
    title,
    assessment,
  ])

  useEffect(() => {
    if (result || finishingRef.current || viewResultOnly) return

    const timer = setInterval(() => {
      setSecondsLeft((previous) => Math.max(0, previous - 1))
    }, 1000)

    return () => clearInterval(timer)
  }, [result, viewResultOnly])

  useEffect(() => {
    if (secondsLeft === 0 && !result && !viewResultOnly) {
      finishExam()
    }
  }, [secondsLeft, result, finishExam, viewResultOnly])

  function formatTime(seconds) {
    const minutes = Math.floor(seconds / 60)
    const remaining = seconds % 60
    return `${String(minutes).padStart(2, '0')}:${String(remaining).padStart(2, '0')}`
  }

  async function submitAnswer() {
    if (!selectedOption || !question || submitting) return

    try {
      setSubmitting(true)
      setError('')

      await apiRequest(`/attempts/${attemptId}/answers`, {
        method: 'POST',
        body: JSON.stringify({
          questionId: question.questionId,
          selectedOptionId: selectedOption,
        }),
      })

      setAnsweredCount((count) => count + 1)

      const next = await apiRequest(
        `/attempts/${attemptId}/next-question`
      )

      if (next.completed) {
        await finishExam()
      } else {
        setQuestion(next)
        setSelectedOption(null)
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  function handleLogout() {
    clearAuth()
    navigate('/login')
  }

  if (result) {
    const score = result.score ?? result.finalScore
    const totalMarks = result.totalMarks
    const percentage = result.percentage
    const questions = Array.isArray(result.questions) ? result.questions : []

    return (
      <div className="exam-result-page">
        <div className="exam-result-shell">
          <div className="exam-result-summary">
            <CheckCircle2 size={58} color="#16a34a" />
            <h1>Assessment Result</h1>
            <p className="exam-result-title">{result.assessmentTitle || title}</p>

            <div className="result-score">
              <span>Your Score</span>
              <strong>
                {score} / {totalMarks ?? '—'}
              </strong>
              {percentage !== undefined && (
                <small>{Number(percentage).toFixed(1)}%</small>
              )}
            </div>

            <div className="result-breakdown">
              <div>
                <strong>{result.correctCount ?? 0}</strong>
                <span>Correct</span>
              </div>
              <div>
                <strong>{result.wrongCount ?? 0}</strong>
                <span>Wrong</span>
              </div>
              <div>
                <strong>{result.unansweredCount ?? 0}</strong>
                <span>Skipped</span>
              </div>
            </div>

            {result.submittedAt && (
              <p className="result-meta">
                Submitted {new Date(result.submittedAt).toLocaleString()}
              </p>
            )}

            <button onClick={() => navigate('/student')}>
              Return to Dashboard
            </button>
          </div>

          <div className="exam-result-review">
            <div className="review-heading">
              <h2>Answer Review</h2>
              <p>See which answers were correct and what the right choice was.</p>
            </div>

            {questions.length === 0 ? (
              <div className="review-empty">
                Detailed answer review is not available for this attempt.
              </div>
            ) : (
              questions.map((item, index) => {
                const status = item.status || (item.isCorrect ? 'CORRECT' : 'WRONG')
                return (
                  <article
                    key={item.questionId || index}
                    className={`review-card status-${status.toLowerCase()}`}
                  >
                    <div className="review-card-top">
                      <div>
                        <span className="review-qnum">Question {index + 1}</span>
                        <span className={`review-diff ${(item.difficulty || '').toLowerCase()}`}>
                          {item.difficulty}
                        </span>
                      </div>
                      <span className={`review-status ${status.toLowerCase()}`}>
                        {status === 'CORRECT' && <CheckCircle2 size={16} />}
                        {status === 'WRONG' && <XCircle size={16} />}
                        {status === 'UNANSWERED' && <CircleHelp size={16} />}
                        {status === 'CORRECT' ? 'Correct' : status === 'WRONG' ? 'Wrong' : 'Unanswered'}
                      </span>
                    </div>

                    <h3>{item.questionText}</h3>

                    <div className="review-options">
                      {(item.options || []).map((option) => {
                        const classes = [
                          'review-option',
                          option.correct ? 'is-correct' : '',
                          option.selected && !option.correct ? 'is-wrong-selected' : '',
                          option.selected ? 'is-selected' : '',
                        ]
                          .filter(Boolean)
                          .join(' ')

                        return (
                          <div key={option.optionId} className={classes}>
                            <span>{option.optionText}</span>
                            <em>
                              {option.correct ? 'Correct answer' : ''}
                              {option.selected && !option.correct ? 'Your answer' : ''}
                              {option.selected && option.correct ? 'Your answer' : ''}
                            </em>
                          </div>
                        )
                      })}
                    </div>

                    <div className="review-footer">
                      <span>
                        Your answer:{' '}
                        <strong>
                          {item.selectedOptionText || 'Not answered'}
                        </strong>
                      </span>
                      <span>
                        Correct answer:{' '}
                        <strong>{item.correctOptionText || '—'}</strong>
                      </span>
                      <span>
                        Marks: {item.marksAwarded ?? 0} / {item.marks ?? 0}
                      </span>
                    </div>
                  </article>
                )
              })
            )}
          </div>
        </div>
      </div>
    )
  }

  const progressPercent = Math.min(answeredCount * 12, 90)

  return (
    <div className="exam-layout">
      <header className="exam-header">
        <div className="exam-brand">
          <span>A</span>
          AssessIQ
        </div>

        <div className="exam-header-title">{title}</div>

        <button className="exam-logout" onClick={handleLogout}>
          <LogOut size={17} />
          Exit
        </button>
      </header>

      <main className="exam-content">
        <div className="exam-topbar">
          <div>
            <span className="exam-eyebrow">STUDENT EXAMINATION</span>
            <h1>{title}</h1>
          </div>

          <div className={`exam-timer ${secondsLeft < 300 ? 'timer-warning' : ''}`}>
            <Clock size={20} />
            <div>
              <small>Time Remaining</small>
              <strong>{formatTime(secondsLeft)}</strong>
            </div>
          </div>
        </div>

        <div className="exam-progress-info">
          <span>Questions answered: {answeredCount}</span>
          <span>
            {question ? `Question ${answeredCount + 1}` : 'Loading'}
          </span>
        </div>

        <div className="exam-progress-track">
          <div
            className="exam-progress-fill"
            style={{ width: `${progressPercent}%` }}
          />
        </div>

        {error && (
          <div className="exam-error">
            <AlertCircle size={18} />
            {error}
          </div>
        )}

        {loading ? (
          <div className="exam-loading">
            Loading your next question...
          </div>
        ) : question && (
          <section className="exam-question-card">
            <div className="question-meta">
              <span className="question-number">
                Question {answeredCount + 1}
              </span>

              <span className={`difficulty-badge ${question.difficulty?.toLowerCase()}`}>
                {question.difficulty}
              </span>
            </div>

            <h2>{question.questionText}</h2>

            <p className="question-instruction">
              Select one correct answer. Options are shuffled each time.
            </p>

            <div className="exam-options">
              {question.options?.map((option, index) => (
                <button
                  key={option.optionId}
                  type="button"
                  className={`exam-option ${
                    selectedOption === option.optionId ? 'selected' : ''
                  }`}
                  onClick={() => setSelectedOption(option.optionId)}
                  disabled={submitting}
                >
                  <span className="option-letter">
                    {String.fromCharCode(65 + index)}
                  </span>

                  <span>{option.optionText}</span>

                  {selectedOption === option.optionId && (
                    <CheckCircle2 size={19} />
                  )}
                </button>
              ))}
            </div>

            <div className="exam-question-footer">
              <span>
                <BookOpen size={16} />
                {question.marks} marks
              </span>

              <button
                className="exam-submit-btn"
                onClick={submitAnswer}
                disabled={!selectedOption || submitting}
              >
                {submitting ? 'Submitting...' : 'Submit & Continue'}
                <ChevronRight size={18} />
              </button>
            </div>
          </section>
        )}

        <div className="exam-bottom-note">
          <AlertCircle size={16} />
          Your answers are saved when you submit each question. Retakes are not allowed after final submit.
        </div>

        <button
          className="exam-finish-btn"
          onClick={() => {
            if (window.confirm('Are you sure you want to submit the exam?')) {
              finishExam()
            }
          }}
          disabled={submitting || loading || !question}
        >
          <Send size={16} />
          Finish Assessment
        </button>
      </main>
    </div>
  )
}
