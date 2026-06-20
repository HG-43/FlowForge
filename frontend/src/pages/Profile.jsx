import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { userApi } from '../api/services'

export default function Profile() {
  const { user } = useAuth()
  const [form, setForm] = useState({
    firstName: user?.firstName || '',
    lastName: user?.lastName || '',
    newPassword: '',
  })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    try {
      const payload = {
        firstName: form.firstName,
        lastName: form.lastName,
      }
      if (form.newPassword) payload.newPassword = form.newPassword
      await userApi.updateProfile(payload)
      setMessage('Profile updated successfully')
      setForm((f) => ({ ...f, newPassword: '' }))
    } catch (err) {
      setError(err.message || 'Update failed')
    }
  }

  return (
    <div className="mx-auto max-w-lg space-y-6">
      <div>
        <h1 className="text-2xl font-bold">My Profile</h1>
        <p className="text-slate-600">{user?.email} · {user?.role}</p>
      </div>
      <div className="card">
        {message && <p className="mb-4 text-sm text-emerald-600">{message}</p>}
        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium">First name</label>
            <input className="input-field" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Last name</label>
            <input className="input-field" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">New password (optional)</label>
            <input type="password" className="input-field" value={form.newPassword} onChange={(e) => setForm({ ...form, newPassword: e.target.value })} minLength={8} />
          </div>
          <button type="submit" className="btn-primary">Save changes</button>
        </form>
      </div>
    </div>
  )
}
