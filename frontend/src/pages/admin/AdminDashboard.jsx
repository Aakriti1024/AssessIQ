import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  LayoutDashboard, Users, BookOpen, ClipboardList,
  LogOut, Shield, Award, CheckCircle2, XCircle
} from 'lucide-react'
import { apiRequest } from '../../services/api'
import { clearAuth, getUser } from '../../services/auth'
import './AdminDashboard.css'

export default function AdminDashboard() {
  const navigate = useNavigate()
  const user = getUser()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [tab, setTab] = useState('teachers')
  const [actionLoading, setActionLoading] = useState(null)

  async function load() {
    try {
      setData(await apiRequest('/admin/overview'))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  function logout() {
    clearAuth()
    navigate('/login')
  }

  async function handleApproval(teacherId, action) {
    setActionLoading(`${action}-${teacherId}`)
    setError('')
    setSuccess('')

    try {
      const result = await apiRequest(
        `/admin/teachers/${teacherId}/${action}`,
        { method: 'POST' }
      )
      setSuccess(result.message || `Teacher ${action}d`)
      await load()
    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoading(null)
    }
  }

  if (loading) {
    return <div className="admin-loading">Loading admin dashboard...</div>
  }

  const pendingTeachers = data?.pendingTeachers || []

  return (
    <div className="admin-layout">
      <aside className="admin-sidebar">
        <div className="admin-logo">
          <span>A</span>
          <h2>AssessIQ</h2>
        </div>

        <div className="admin-nav-label">ADMIN ONLY</div>
        <nav>
          <a className="admin-nav-active">
            <LayoutDashboard size={19} />
            Overview
          </a>
          <a href="#approvals">
            <Shield size={19} />
            Approvals ({pendingTeachers.length})
          </a>
          <a href="#people" onClick={() => setTab('teachers')}>
            <Users size={19} />
            Teachers
          </a>
          <a href="#people" onClick={() => setTab('students')}>
            <BookOpen size={19} />
            Students
          </a>
          <a href="#assessments">
            <ClipboardList size={19} />
            Assessments
          </a>
        </nav>

        <button className="admin-logout" onClick={logout}>
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="admin-main">
        <header className="admin-header">
          <div>
            <h1>Admin Dashboard</h1>
            <p>
              Private control panel for{' '}
              {data?.organizationName || 'your organization'}.
              Only admin accounts can access this page.
            </p>
          </div>
          <div className="admin-profile">
            <div className="admin-avatar">
              {(user?.fullName || 'A').charAt(0).toUpperCase()}
            </div>
            <span>{user?.fullName || 'Admin'}</span>
          </div>
        </header>

        {error && <div className="admin-error">{error}</div>}
        {success && <div className="admin-success">{success}</div>}

        <section className="admin-welcome">
          <div>
            <span>SECURE ADMIN ACCESS</span>
            <h2>Welcome{user?.fullName ? `, ${user.fullName.split(' ')[0]}` : ''}!</h2>
            <p>Approve teachers and monitor students, quizzes, and attempts.</p>
          </div>
          <Shield size={70} />
        </section>

        <section className="admin-stats">
          <div className="admin-stat-card">
            <Users />
            <div>
              <span>Teachers</span>
              <h3>{data?.teacherCount ?? 0}</h3>
            </div>
          </div>
          <div className="admin-stat-card">
            <BookOpen />
            <div>
              <span>Students</span>
              <h3>{data?.studentCount ?? 0}</h3>
            </div>
          </div>
          <div className="admin-stat-card">
            <Shield />
            <div>
              <span>Pending Approvals</span>
              <h3>{data?.pendingTeacherCount ?? 0}</h3>
            </div>
          </div>
          <div className="admin-stat-card">
            <Award />
            <div>
              <span>Submitted Attempts</span>
              <h3>{data?.submittedCount ?? 0}</h3>
            </div>
          </div>
        </section>

        <section className="admin-section" id="approvals">
          <div className="admin-section-heading">
            <div>
              <h2>Teacher Approval Requests</h2>
              <p>Approve or reject teachers before they can log in.</p>
            </div>
          </div>

          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {pendingTeachers.map((teacher) => (
                  <tr key={teacher.id}>
                    <td>{teacher.fullName}</td>
                    <td>{teacher.email}</td>
                    <td>
                      <span className="admin-badge pending">PENDING</span>
                    </td>
                    <td className="admin-action-cell">
                      <button
                        className="admin-approve-btn"
                        disabled={actionLoading !== null}
                        onClick={() => handleApproval(teacher.id, 'approve')}
                      >
                        <CheckCircle2 size={16} />
                        {actionLoading === `approve-${teacher.id}`
                          ? 'Approving...'
                          : 'Approve'}
                      </button>
                      <button
                        className="admin-reject-btn"
                        disabled={actionLoading !== null}
                        onClick={() => handleApproval(teacher.id, 'reject')}
                      >
                        <XCircle size={16} />
                        {actionLoading === `reject-${teacher.id}`
                          ? 'Rejecting...'
                          : 'Reject'}
                      </button>
                    </td>
                  </tr>
                ))}
                {pendingTeachers.length === 0 && (
                  <tr>
                    <td colSpan="4">No pending teacher requests.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        <section className="admin-section" id="people">
          <div className="admin-section-heading">
            <div>
              <h2>People</h2>
              <p>Teachers and students in this organization.</p>
            </div>
            <div className="admin-tabs">
              <button
                className={tab === 'teachers' ? 'active' : ''}
                onClick={() => setTab('teachers')}
              >
                Teachers ({data?.teachers?.length || 0})
              </button>
              <button
                className={tab === 'students' ? 'active' : ''}
                onClick={() => setTab('students')}
              >
                Students ({data?.students?.length || 0})
              </button>
            </div>
          </div>

          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Approval</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(tab === 'teachers' ? data?.teachers : data?.students)?.map((person) => (
                  <tr key={person.id}>
                    <td>{person.fullName}</td>
                    <td>{person.email}</td>
                    <td>{person.role}</td>
                    <td>
                      <span className={`admin-badge ${(person.approvalStatus || 'APPROVED').toLowerCase()}`}>
                        {person.approvalStatus || 'APPROVED'}
                      </span>
                    </td>
                    <td>
                      <span className={`admin-badge ${person.active ? 'active' : 'inactive'}`}>
                        {person.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                  </tr>
                ))}
                {(tab === 'teachers' ? data?.teachers : data?.students)?.length === 0 && (
                  <tr>
                    <td colSpan="5">No users found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        <section className="admin-section" id="assessments">
          <div className="admin-section-heading">
            <div>
              <h2>Assessments</h2>
              <p>All quizzes created in this organization.</p>
            </div>
          </div>

          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Teacher</th>
                  <th>Marks</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(data?.assessments || []).map((assessment) => (
                  <tr key={assessment.id}>
                    <td>{assessment.title}</td>
                    <td>{assessment.createdBy}</td>
                    <td>{assessment.totalMarks}</td>
                    <td>
                      <span className={`admin-badge ${assessment.status.toLowerCase()}`}>
                        {assessment.status}
                      </span>
                    </td>
                  </tr>
                ))}
                {(data?.assessments || []).length === 0 && (
                  <tr>
                    <td colSpan="4">No assessments found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        <section className="admin-section">
          <div className="admin-section-heading">
            <div>
              <h2>Recent Student Attempts</h2>
              <p>Latest exam activity across the organization.</p>
            </div>
          </div>

          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Assessment</th>
                  <th>Score</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(data?.recentAttempts || []).map((attempt) => (
                  <tr key={attempt.attemptId}>
                    <td>{attempt.studentName}</td>
                    <td>{attempt.assessmentTitle}</td>
                    <td>
                      {attempt.score == null
                        ? '—'
                        : `${attempt.score} / ${attempt.totalMarks}`}
                    </td>
                    <td>
                      <span className={`admin-badge ${attempt.status.toLowerCase()}`}>
                        {attempt.status}
                      </span>
                    </td>
                  </tr>
                ))}
                {(data?.recentAttempts || []).length === 0 && (
                  <tr>
                    <td colSpan="4">No attempts yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      </main>
    </div>
  )
}
