import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { apiRequest } from '../../services/api'
import { getRole, isAuthenticated } from '../../services/auth'
import { homePathForRole } from '../../services/navigation'
import './Login.css'

export default function Signup() {
  const navigate = useNavigate()
  const [form, setForm] = useState({
    organizationId: '1',
    fullName: '',
    email: '',
    password: '',
    role: 'STUDENT',
  })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  if (isAuthenticated()) {
    return <Navigate to={homePathForRole(getRole())} replace />
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const data = await apiRequest('/auth/register', {
        method: 'POST',
        body: JSON.stringify({
          organizationId: Number(form.organizationId),
          fullName: form.fullName.trim(),
          email: form.email.trim(),
          password: form.password,
          role: form.role,
        }),
      })

      if (form.role === 'TEACHER' || data.requiresApproval) {
        setSuccess(
          'Teacher request sent. An admin must approve your account before you can log in.'
        )
      } else {
        setSuccess('Student account created. You can sign in now.')
        setTimeout(() => navigate('/login'), 900)
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-brand">
        <div className="brand-logo">A</div>
        <h1>AssessIQ</h1>
        <p>Create your teacher or student account.</p>
        <div className="brand-feature">
          <h2>Join your organization.</h2>
          <p>
            Students can join immediately. Teachers send an approval request
            to the admin before access is granted.
          </p>
        </div>
      </div>

      <div className="login-panel">
        <form className="login-card" onSubmit={handleSubmit}>
          <h2>Create account</h2>
          <p>Sign up as a teacher or student.</p>

          <label htmlFor="organizationId">Organization ID</label>
          <input
            id="organizationId"
            type="number"
            min="1"
            required
            value={form.organizationId}
            onChange={(e) =>
              setForm({ ...form, organizationId: e.target.value })
            }
          />

          <label htmlFor="fullName">Full name</label>
          <input
            id="fullName"
            type="text"
            required
            maxLength={150}
            placeholder="Your full name"
            value={form.fullName}
            onChange={(e) =>
              setForm({ ...form, fullName: e.target.value })
            }
          />

          <label htmlFor="email">Email address</label>
          <input
            id="email"
            type="email"
            required
            placeholder="Enter your email"
            value={form.email}
            onChange={(e) =>
              setForm({ ...form, email: e.target.value })
            }
          />

          <label htmlFor="password">Password</label>
          <input
            id="password"
            type="password"
            required
            minLength={8}
            placeholder="At least 8 characters"
            value={form.password}
            onChange={(e) =>
              setForm({ ...form, password: e.target.value })
            }
          />

          <label htmlFor="role">Register as</label>
          <select
            id="role"
            value={form.role}
            onChange={(e) => setForm({ ...form, role: e.target.value })}
          >
            <option value="STUDENT">Student</option>
            <option value="TEACHER">Teacher</option>
          </select>

          {form.role === 'TEACHER' && (
            <div className="login-note">
              Teacher accounts need admin approval. After signup, wait for the
              admin to approve your request, then sign in.
            </div>
          )}

          {error && <div className="login-error">{error}</div>}
          {success && <div className="login-success">{success}</div>}

          <button type="submit" disabled={loading}>
            {loading
              ? 'Submitting...'
              : form.role === 'TEACHER'
                ? 'Send approval request'
                : 'Sign up'}
          </button>

          <div className="login-footer">
            Already have an account? <Link to="/login">Sign in</Link>
          </div>
        </form>
      </div>
    </div>
  )
}
