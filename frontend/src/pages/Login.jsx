import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Zap } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(email, password.trim())
      navigate('/dashboard', { replace: true })
    } catch (err) {
      const msg = err.response?.data?.message
        || err.message
        || 'Login failed. Check email and password (passwords are case-sensitive).'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-screen">
      <div className="hidden w-1/2 bg-gradient-to-br from-brand-700 via-brand-600 to-indigo-800 lg:flex lg:flex-col lg:justify-center lg:px-16">
        <Zap className="mb-6 h-12 w-12 text-white" />
        <h1 className="text-4xl font-bold text-white">FlowForge</h1>
        <p className="mt-4 max-w-md text-lg text-indigo-100">
          Enterprise workflow automation for modern teams. Manage projects, tasks, and collaboration in real time.
        </p>
        <div className="mt-8 space-y-2 text-sm text-indigo-200">
          <p>Demo: admin@flowforge.io / Admin@123</p>
          <p>Demo: manager@flowforge.io / Manager@123</p>
          <p>Demo: employee@flowforge.io / Employee@123</p>
        </div>
      </div>

      <div className="flex w-full flex-col justify-center px-8 lg:w-1/2 lg:px-20">
        <div className="mx-auto w-full max-w-md">
          <h2 className="text-2xl font-bold text-slate-900">Sign in</h2>
          <p className="mt-2 text-slate-600">Welcome back! Enter your credentials.</p>

          {error && (
            <div className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</div>
          )}

          <form onSubmit={handleSubmit} className="mt-8 space-y-5">
            <div>
              <label className="mb-1 block text-sm font-medium text-slate-700">Email</label>
              <input type="email" className="input-field" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium text-slate-700">Password</label>
              <input type="password" className="input-field" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
            <button type="submit" className="btn-primary w-full" disabled={loading}>
              {loading ? 'Signing in...' : 'Sign in'}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-slate-600">
            Don&apos;t have an account?{' '}
            <Link to="/register" className="font-semibold text-brand-600 hover:text-brand-700">Register</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
