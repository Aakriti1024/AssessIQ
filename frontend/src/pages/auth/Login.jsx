import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { apiRequest } from '../../services/api'
import { getRole, isAuthenticated, saveAuth } from '../../services/auth'
import { homePathForRole } from '../../services/navigation'
import './Login.css'

export default function Login() {
  const navigate = useNavigate()
  const [form, setForm] = useState({
    organizationId: '1',
    
    email: '',
    password: '',
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (isAuthenticated()) {
    return <Navigate to={homePathForRole(getRole())} replace />
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      const data = await apiRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify({
          organizationId: Number(form.organizationId),
          email: form.email,
          password: form.password,
        }),
      })

      saveAuth(data)
      navigate(homePathForRole(data.role))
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
        <p>Smarter assessments. Meaningful insights.</p>
        <div className="brand-feature">
          <h2>Learning that adapts to you.</h2>
          <p>
            Intelligent assessments, personalized difficulty,
            and actionable performance analytics.
          </p>
        </div>
      </div>

      <div className="login-panel">
        <form className="login-card" onSubmit={handleSubmit}>
          <h2>Welcome back</h2>
          <p>Sign in to your AssessIQ account.</p>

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
            placeholder="Enter your password"
            value={form.password}
            onChange={(e) =>
              setForm({ ...form, password: e.target.value })
            }
          />

          {error && <div className="login-error">{error}</div>}

          <button type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>

          <div className="login-footer">
            New here? <Link to="/signup">Create an account</Link>
            <br />
            
          </div>
        </form>
      </div>
    </div>
  )
}
