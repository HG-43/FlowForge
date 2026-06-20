import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { Plus } from 'lucide-react'
import { projectApi, taskApi, userApi } from '../api/services'
import StatusBadge from '../components/StatusBadge'
import { useAuth } from '../context/AuthContext'
import { canManageProjects } from '../utils/roles'

export default function ProjectDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const canManage = canManageProjects(user)
  const [project, setProject] = useState(null)
  const [tasks, setTasks] = useState([])
  const [users, setUsers] = useState([])
  const [filters, setFilters] = useState({ status: '', priority: '' })
  const [showModal, setShowModal] = useState(false)
  const [taskForm, setTaskForm] = useState({ title: '', description: '', priority: 'MEDIUM', dueDate: '', assigneeId: '' })

  const load = () => {
    projectApi.get(id).then(setProject)
    const params = { page: 0, size: 50 }
    if (filters.status) params.status = filters.status
    if (filters.priority) params.priority = filters.priority
    taskApi.listByProject(id, params).then((res) => setTasks(res.content || []))
  }

  useEffect(() => {
    load()
    if (canManage) {
      userApi.list({ employeesOnly: true }).then(setUsers).catch(() => {})
    }
  }, [id, filters, canManage])

  const handleCreateTask = async (e) => {
    e.preventDefault()
    await taskApi.create({
      ...taskForm,
      projectId: Number(id),
      assigneeId: taskForm.assigneeId ? Number(taskForm.assigneeId) : null,
      dueDate: taskForm.dueDate || null,
    })
    setShowModal(false)
    setTaskForm({ title: '', description: '', priority: 'MEDIUM', dueDate: '', assigneeId: '' })
    load()
  }

  const updateTaskStatus = async (taskId, status) => {
    const task = tasks.find((t) => t.id === taskId)
    if (canManage) {
      await taskApi.update(taskId, { ...task, projectId: Number(id), status })
    } else {
      await taskApi.updateStatus(taskId, { status, progress: status === 'DONE' ? 100 : task.progress })
    }
    load()
  }

  if (!project) return <p className="text-slate-500">Loading...</p>

  return (
    <div className="space-y-6">
      <div className="card">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold">{project.name}</h1>
            <p className="mt-1 text-slate-600">{project.description}</p>
          </div>
          <StatusBadge value={project.status} />
        </div>
        <div className="mt-4 flex flex-wrap gap-4 text-sm text-slate-500">
          <span>Deadline: {project.deadline || 'None'}</span>
          <span>Tasks: {project.taskCount}</span>
          <span>Members: {project.members?.map((m) => m.fullName).join(', ')}</span>
        </div>
        {canManage && project.status !== 'ARCHIVED' && (
          <button type="button" className="btn-secondary mt-4 text-sm" onClick={() => projectApi.archive(id).then(load)}>
            Archive project
          </button>
        )}
      </div>

      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex gap-2">
          <select className="input-field w-auto" value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })}>
            <option value="">All statuses</option>
            {['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE', 'BLOCKED'].map((s) => (
              <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>
            ))}
          </select>
          <select className="input-field w-auto" value={filters.priority} onChange={(e) => setFilters({ ...filters, priority: e.target.value })}>
            <option value="">All priorities</option>
            {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => (
              <option key={p} value={p}>{p}</option>
            ))}
          </select>
        </div>
        {canManage && (
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Plus className="mr-2 h-4 w-4" /> Add Task
          </button>
        )}
      </div>

      <div className="space-y-3">
        {tasks.map((t) => {
          const isAssignee = t.assignee?.id === user?.id
          const canUpdateStatus = canManage || isAssignee
          return (
            <div key={t.id} className="card flex flex-wrap items-center justify-between gap-4">
              <div>
                <h3 className="font-medium">{t.title}</h3>
                <p className="text-sm text-slate-500">{t.assignee?.fullName || 'Unassigned'} · Due {t.dueDate || '—'}</p>
              </div>
              <div className="flex items-center gap-3">
                <StatusBadge value={t.priority} />
                {canUpdateStatus ? (
                  <select
                    className="input-field w-auto text-sm"
                    value={t.status}
                    onChange={(e) => updateTaskStatus(t.id, e.target.value)}
                  >
                    {['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE', 'BLOCKED'].map((s) => (
                      <option key={s} value={s}>{s}</option>
                    ))}
                  </select>
                ) : (
                  <StatusBadge value={t.status} />
                )}
                <div className="w-24">
                  <div className="mb-1 flex justify-between text-xs text-slate-500">
                    <span>Progress</span>
                    <span>{t.progress}%</span>
                  </div>
                  <div className="h-2 rounded-full bg-slate-200">
                    <div className="h-2 rounded-full bg-brand-600" style={{ width: `${t.progress}%` }} />
                  </div>
                </div>
              </div>
            </div>
          )
        })}
      </div>

      {showModal && canManage && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="card w-full max-w-lg">
            <h2 className="mb-4 text-lg font-semibold">Create Task</h2>
            <form onSubmit={handleCreateTask} className="space-y-4">
              <input className="input-field" placeholder="Title" value={taskForm.title} onChange={(e) => setTaskForm({ ...taskForm, title: e.target.value })} required />
              <textarea className="input-field" rows={2} placeholder="Description" value={taskForm.description} onChange={(e) => setTaskForm({ ...taskForm, description: e.target.value })} />
              <select className="input-field" value={taskForm.priority} onChange={(e) => setTaskForm({ ...taskForm, priority: e.target.value })}>
                {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map((p) => <option key={p} value={p}>{p}</option>)}
              </select>
              <input type="date" className="input-field" value={taskForm.dueDate} onChange={(e) => setTaskForm({ ...taskForm, dueDate: e.target.value })} />
              <select className="input-field" value={taskForm.assigneeId} onChange={(e) => setTaskForm({ ...taskForm, assigneeId: e.target.value })}>
                <option value="">Unassigned</option>
                {users.map((u) => <option key={u.id} value={u.id}>{u.fullName}</option>)}
              </select>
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
