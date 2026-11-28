
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  LayoutDashboard, ClipboardList, BookOpen,
  Users, LogOut, Plus, BarChart3, Award,
  Clock, TrendingUp
} from 'lucide-react'
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer
} from 'recharts'
import { apiRequest } from '../../services/api'
import { clearAuth, getUser } from '../../services/auth'
import './TeacherDashboard.css'

export default function TeacherDashboard() {
  const navigate = useNavigate()

  const [assessments, setAssessments] = useState([])
  const [analytics, setAnalytics] = useState(null)
  const [selectedId, setSelectedId] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const user = getUser()

  useEffect(() => {
    async function loadAssessments() {
      try {
        const data = await apiRequest('/assessments')
        const list = Array.isArray(data) ? data : []
        setAssessments(list)

        const mine = list.filter(
          (a) => String(a.createdBy) === String(user?.userId)
        )
        const preferred =
          mine.find((a) => a.status === 'PUBLISHED') ||
          mine[0] ||
          list.find((a) => a.status === 'PUBLISHED') ||
          list[0]

        if (preferred) setSelectedId(String(preferred.id))
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    loadAssessments()
  }, [user?.userId])

  useEffect(() => {
    if (!selectedId) {
      setAnalytics(null)
      return
    }

    async function loadAnalytics() {
      try {
        setError('')
        setAnalytics(
          await apiRequest(`/assessments/${selectedId}/analytics`)
        )
      } catch (err) {
        setAnalytics(null)
        setError(err.message)
      }
    }

    loadAnalytics()
  }, [selectedId])

  function logout() {
    clearAuth()
    navigate('/login')
  }

  const published = assessments.filter(
    a => a.status === 'PUBLISHED'
  )

  const chartData = (analytics?.studentResults || []).map(
    (student, index) => ({
      name: `Student ${student.studentId || index + 1}`,
      score: student.score ?? 0,
      percentage: student.percentage ?? 0
    })
  )

  if (loading) {
    return <div className="teacher-loading">Loading dashboard...</div>
  }

  return (
    <div className="teacher-layout">
      <aside className="teacher-sidebar">
        <div className="teacher-logo">
          <span>A</span>
          <h2>AssessIQ</h2>
        </div>

        <div className="teacher-nav-label">WORKSPACE</div>

        <nav>
          <a className="teacher-nav-active">
            <LayoutDashboard size={19} />
            Overview
          </a>
          <a href="#assessments">
            <ClipboardList size={19} />
            Assessments
          </a>
          <a href="#analytics">
            <BarChart3 size={19} />
            Analytics
          </a>
          <a
            href="/teacher/questions"
            onClick={(e) => {
              e.preventDefault()
              navigate('/teacher/questions')
            }}
          >
            <BookOpen size={19} />
            Question Bank
          </a>
        </nav>

        <button className="teacher-logout" onClick={logout}>
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="teacher-main">
        <header className="teacher-header">
          <div>
            <h1>Teacher Dashboard</h1>
            <p>Manage assessments and monitor student performance.</p>
          </div>

          <div className="teacher-profile">
            <div className="teacher-avatar">
              {(user?.fullName || 'T').charAt(0).toUpperCase()}
            </div>
            <span>{user?.fullName || 'Teacher'}</span>
          </div>
        </header>

        {error && <div className="teacher-error">{error}</div>}

        <section className="teacher-welcome">
          <div>
            <span>ASSESSIQ EDUCATOR PORTAL</span>
            <h2>Welcome back{user?.fullName ? `, ${user.fullName.split(' ')[0]}` : ''}!</h2>
            <p>
              Create assessments, evaluate performance and
              gain meaningful insights into student learning.
            </p>
          </div>
          <BarChart3 size={75} />
        </section>

        <section className="teacher-stats">
          <div className="teacher-stat-card">
            <div className="teacher-stat-icon blue">
              <ClipboardList />
            </div>
            <div>
              <span>Total Assessments</span>
              <h3>{assessments.length}</h3>
            </div>
          </div>

          <div className="teacher-stat-card">
            <div className="teacher-stat-icon green">
              <BookOpen />
            </div>
            <div>
              <span>Published Assessments</span>
              <h3>{published.length}</h3>
            </div>
          </div>

          <div className="teacher-stat-card">
            <div className="teacher-stat-icon purple">
              <Users />
            </div>
            <div>
              <span>Student Attempts</span>
              <h3>{analytics?.totalAttempts ?? '—'}</h3>
            </div>
          </div>

          <div className="teacher-stat-card">
            <div className="teacher-stat-icon orange">
              <TrendingUp />
            </div>
            <div>
              <span>Average Score</span>
              <h3>
                {analytics
                  ? Number(analytics.averagePercentage || 0).toFixed(1) + '%'
                  : '—'}
              </h3>
            </div>
          </div>
        </section>

        <section className="teacher-assessments" id="assessments">
          <div className="teacher-section-heading">
            <div>
              <h2>Assessment Management</h2>
              <p>View and manage your assessments.</p>
            </div>

            <button
              onClick={() => navigate('/teacher/assessments/new')}
              className="teacher-create-btn"
            >
              <Plus size={18} />
              Create Assessment
            </button>
          </div>

          <div className="teacher-table-wrapper">
            <table className="teacher-table">
              <thead>
                <tr>
                  <th>Assessment</th>
                  <th>Duration</th>
                  <th>Total Marks</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {assessments.map(a => (
                  <tr key={a.id}>
                    <td>
                      <strong>{a.title}</strong>
                      <small>ID: {a.id}</small>
                    </td>
                    <td>{a.durationMinutes} min</td>
                    <td>{a.totalMarks}</td>
                    <td>
                      <span className={`teacher-status ${a.status.toLowerCase()}`}>
                        {a.status}
                      </span>
                    </td>
                    <td className="teacher-actions">
                      <button
                        className="teacher-view-btn"
                        onClick={() => navigate(`/teacher/assessments/${a.id}`)}
                      >
                        Manage
                      </button>
                      <button
                        className="teacher-view-btn"
                        onClick={() => {
                          setSelectedId(String(a.id))
                          document.getElementById('analytics')?.scrollIntoView({
                            behavior: 'smooth'
                          })
                        }}
                      >
                        Analytics
                      </button>
                    </td>
                  </tr>
                ))}

                {assessments.length === 0 && (
                  <tr>
                    <td colSpan="5">No assessments found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        <section className="teacher-analytics" id="analytics">
          <div className="teacher-section-heading">
            <div>
              <h2>Student Performance Analytics</h2>
              <p>Analyze results for individual assessments.</p>
            </div>

            <select
              value={selectedId}
              onChange={e => setSelectedId(e.target.value)}
            >
              {assessments.map(a => (
                <option key={a.id} value={a.id}>
                  {a.title}
                </option>
              ))}
            </select>
          </div>

          {analytics ? (
            <>
              <div className="analytics-summary">
                <div>
                  <span>Total Attempts</span>
                  <strong>{analytics.totalAttempts ?? 0}</strong>
                </div>
                <div>
                  <span>Submitted</span>
                  <strong>{analytics.submittedCount ?? 0}</strong>
                </div>
                <div>
                  <span>Average Score</span>
                  <strong>
                    {Number(analytics.averageScore ?? 0).toFixed(1)}
                    <small style={{ display: 'block', fontSize: 12, fontWeight: 500 }}>
                      {Number(analytics.averagePercentage || 0).toFixed(1)}%
                    </small>
                  </strong>
                </div>
                <div>
                  <span>Highest / Lowest</span>
                  <strong>
                    {analytics.highestScore ?? '—'} / {analytics.lowestScore ?? '—'}
                  </strong>
                </div>
              </div>

              <div className="teacher-chart-card">
                <h3>Student Score Distribution</h3>

                {chartData.length > 0 ? (
                  <ResponsiveContainer width="100%" height={300}>
                    <BarChart data={chartData}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} />
                      <XAxis dataKey="name" />
                      <YAxis />
                      <Tooltip />
                      <Bar dataKey="score" fill="#3266d6" radius={[6, 6, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                ) : (
                  <div className="teacher-no-data">
                    <Users size={35} />
                    <p>No student submissions available for this assessment.</p>
                  </div>
                )}
              </div>

              <div className="teacher-table-wrapper">
                <h3 className="teacher-results-title">Individual Student Results</h3>

                <table className="teacher-table">
                  <thead>
                    <tr>
                      <th>Student ID</th>
                      <th>Score</th>
                      <th>Percentage</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(analytics.studentResults || []).map(student => (
                      <tr key={student.attemptId}>
                        <td>{student.studentId}</td>
                        <td>{student.score} / {student.totalMarks}</td>
                        <td>{Number(student.percentage || 0).toFixed(1)}%</td>
                        <td>
                          <span className="teacher-status published">
                            Submitted
                          </span>
                        </td>
                      </tr>
                    ))}

                    {chartData.length === 0 && (
                      <tr>
                        <td colSpan="4">No student results available.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </>
          ) : (
            <div className="teacher-no-data">
              <Clock size={30} />
              <p>Select an assessment to view its analytics.</p>
            </div>
          )}
        </section>

        <section id="question-bank" className="teacher-question-link">
          <BookOpen size={25} />
          <div>
            <h3>Question Bank</h3>
            <p>Manage your MCQs and difficulty levels.</p>
          </div>
          <button onClick={() => navigate('/teacher/questions')}>
            Manage Questions
          </button>
        </section>
      </main>
    </div>
  )
}
