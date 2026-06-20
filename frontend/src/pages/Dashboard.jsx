import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { analyticsApi, projectApi, taskApi, adminApi } from '../api/services'
import DashboardStats from '../components/DashboardStats'
import StatusBadge from '../components/StatusBadge'
import { useAuth } from '../context/AuthContext'
import { isAdmin, isManagerOrAdmin } from '../utils/roles'

export default function Dashboard() {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)
  const [projects, setProjects] = useState([])
  const [tasks, setTasks] = useState([])

  useEffect(() => {
    const loadStats = isAdmin(user)
      ? adminApi.platformAnalytics().catch(() => analyticsApi.dashboard())
      : isManagerOrAdmin(user)
        ? analyticsApi.team().catch(() => analyticsApi.dashboard())
        : analyticsApi.dashboard()

    Promise.all([
      loadStats.catch(() => null),
      projectApi.list({ page: 0, size: 5 }),
      taskApi.myTasks({ page: 0, size: 50 }),
    ]).then(([analytics, proj, tsk]) => {
      const projectList = proj?.content || []
      const taskList = tsk?.content || []
      const pending = taskList.filter((t) => t.status !== 'DONE').length
      const overdue = taskList.filter(
        (t) => t.dueDate && t.dueDate < new Date().toISOString().slice(0, 10) && t.status !== 'DONE'
      ).length

      setStats(analytics ?? {
        totalProjects: projectList.length,
        totalTasks: taskList.length,
        pendingTasks: pending,
        overdueTasks: overdue,
      })
      setProjects(projectList)
      setTasks(taskList.slice(0, 5))
    })
  }, [user])

  const title = isAdmin(user)
    ? 'Admin Dashboard'
    : isManagerOrAdmin(user)
      ? 'Manager Dashboard'
      : 'My Dashboard'

  const subtitle = isAdmin(user)
    ? 'Organization-wide metrics and system overview'
    : isManagerOrAdmin(user)
      ? 'Team and project productivity insights'
      : 'Your personal tasks and productivity'

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
        <p className="text-slate-600">{subtitle}</p>
      </div>

      <DashboardStats stats={stats} />

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="card">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="font-semibold">{isManagerOrAdmin(user) ? 'Recent Projects' : 'My Projects'}</h2>
            <Link to="/projects" className="text-sm text-brand-600 hover:underline">View all</Link>
          </div>
          <div className="space-y-3">
            {projects.length === 0 ? (
              <p className="text-sm text-slate-500">No projects yet</p>
            ) : (
              projects.map((p) => (
                <Link key={p.id} to={`/projects/${p.id}`} className="flex items-center justify-between rounded-lg border p-3 hover:bg-slate-50">
                  <span className="font-medium">{p.name}</span>
                  <StatusBadge value={p.status} />
                </Link>
              ))
            )}
          </div>
        </div>

        <div className="card">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="font-semibold">My Tasks</h2>
            <Link to="/tasks" className="text-sm text-brand-600 hover:underline">View all</Link>
          </div>
          <div className="space-y-3">
            {tasks.length === 0 ? (
              <p className="text-sm text-slate-500">No tasks assigned</p>
            ) : (
              tasks.map((t) => (
                <div key={t.id} className="flex items-center justify-between rounded-lg border p-3">
                  <div>
                    <p className="font-medium">{t.title}</p>
                    <p className="text-xs text-slate-500">{t.projectName}</p>
                  </div>
                  <StatusBadge value={t.status} />
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      {isAdmin(user) && (
        <div className="card border-brand-200 bg-brand-50/50">
          <h2 className="mb-2 font-semibold text-brand-900">Admin quick links</h2>
          <div className="flex flex-wrap gap-3 text-sm">
            <Link to="/admin/users" className="text-brand-700 hover:underline">User management</Link>
            <Link to="/admin/audit" className="text-brand-700 hover:underline">Audit logs</Link>
            <Link to="/admin/settings" className="text-brand-700 hover:underline">System settings</Link>
            <Link to="/analytics" className="text-brand-700 hover:underline">Platform analytics</Link>
          </div>
        </div>
      )}
    </div>
  )
}
