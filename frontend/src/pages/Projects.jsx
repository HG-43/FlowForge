import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Plus } from 'lucide-react'
import { projectApi, userApi } from '../api/services'
import StatusBadge from '../components/StatusBadge'
import { useAuth } from '../context/AuthContext'
import { canManageProjects } from '../utils/roles'

export default function Projects() {
  const { user } = useAuth()
  const canManage = canManageProjects(user)
  const [projects, setProjects] = useState([])
  const [users, setUsers] = useState([])
  const [showModal, setShowModal] = useState(false)
  const [form, setForm] = useState({ name: '', description: '', status: 'PLANNING', deadline: '', memberIds: [] })
  const [loading, setLoading] = useState(true)

  const load = () => {
    projectApi.list({ page: 0, size: 50 }).then((res) => {
      setProjects(res.content || [])
      setLoading(false)
    })
  }

  useEffect(() => {
    load()
    if (canManage) {
      userApi.list({ employeesOnly: true }).then(setUsers).catch(() => {})
    }
  }, [canManage])

  const handleCreate = async (e) => {
    e.preventDefault()
    const payload = {
      ...form,
      memberIds: form.memberIds.map(Number),
      deadline: form.deadline || null,
    }
    await projectApi.create(payload)
    setShowModal(false)
    setForm({ name: '', description: '', status: 'PLANNING', deadline: '', memberIds: [] })
    load()
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Projects</h1>
          <p className="text-slate-600">Manage your team projects</p>
        </div>
        {canManage && (
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Plus className="mr-2 h-4 w-4" /> New Project
          </button>
        )}
      </div>

      {loading ? (
        <p className="text-slate-500">Loading...</p>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {projects.map((p) => (
            <Link key={p.id} to={`/projects/${p.id}`} className="card transition hover:shadow-md">
              <div className="mb-3 flex items-start justify-between">
                <h3 className="font-semibold text-slate-900">{p.name}</h3>
                <StatusBadge value={p.status} />
              </div>
              <p className="mb-4 line-clamp-2 text-sm text-slate-600">{p.description || 'No description'}</p>
              <div className="flex items-center justify-between text-xs text-slate-500">
                <span>{p.taskCount} tasks</span>
                <span>{p.members?.length || 0} members</span>
              </div>
            </Link>
          ))}
        </div>
      )}

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="card w-full max-w-lg">
            <h2 className="mb-4 text-lg font-semibold">Create Project</h2>
            <form onSubmit={handleCreate} className="space-y-4">
              <input className="input-field" placeholder="Project name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
              <textarea className="input-field" rows={3} placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              <input type="date" className="input-field" value={form.deadline} onChange={(e) => setForm({ ...form, deadline: e.target.value })} />
              <select className="input-field" multiple value={form.memberIds} onChange={(e) => setForm({ ...form, memberIds: Array.from(e.target.selectedOptions, (o) => o.value) })}>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>{u.fullName}</option>
                ))}
              </select>
              <p className="text-xs text-slate-500">Hold Ctrl/Cmd to select multiple members</p>
              <div className="flex gap-3">
                <button type="submit" className="btn-primary flex-1">Create</button>
                <button type="button" className="btn-secondary flex-1" onClick={() => setShowModal(false)}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}
