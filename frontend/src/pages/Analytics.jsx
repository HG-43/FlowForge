import { useEffect, useState } from 'react'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts'
import { analyticsApi, adminApi } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { isAdmin } from '../utils/roles'

const COLORS = ['#6366f1', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6']

export default function Analytics() {
  const { user } = useAuth()
  const [data, setData] = useState(null)

  useEffect(() => {
    const loader = isAdmin(user)
      ? adminApi.platformAnalytics()
      : analyticsApi.team()
    loader.then(setData).catch(() => {})
  }, [user])

  if (!data) return <p className="text-slate-500">Loading analytics...</p>

  const statusData = Object.entries(data.tasksByStatus || {}).map(([name, value]) => ({ name: name.replace(/_/g, ' '), value }))
  const weeklyData = data.weeklyPerformance || []

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold">{isAdmin(user) ? 'Platform Analytics' : 'Team Analytics'}</h1>
        <p className="text-slate-600">
          {isAdmin(user) ? 'Organization-wide metrics and workload distribution' : 'Team productivity and project insights'}
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {[
          { label: 'Completed', value: data.completedTasks },
          { label: 'Pending', value: data.pendingTasks },
          { label: 'Overdue', value: data.overdueTasks },
          { label: 'Total', value: data.totalTasks },
        ].map(({ label, value }) => (
          <div key={label} className="card text-center">
            <p className="text-sm text-slate-500">{label}</p>
            <p className="text-3xl font-bold text-brand-600">{value}</p>
          </div>
        ))}
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="card">
          <h2 className="mb-4 font-semibold">Tasks by Status</h2>
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={statusData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={100} label>
                {statusData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h2 className="mb-4 font-semibold">Weekly Performance</h2>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={weeklyData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="week" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="completed" fill="#6366f1" name="Completed" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card">
        <h2 className="mb-4 font-semibold">Team Workload</h2>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b text-left text-slate-500">
                <th className="pb-3 pr-4">Member</th>
                <th className="pb-3 pr-4">Assigned</th>
                <th className="pb-3 pr-4">Completed</th>
                <th className="pb-3">Pending</th>
              </tr>
            </thead>
            <tbody>
              {(data.userWorkloads || []).map((w) => (
                <tr key={w.userId} className="border-b border-slate-100">
                  <td className="py-3 font-medium">{w.userName}</td>
                  <td className="py-3">{w.assignedTasks}</td>
                  <td className="py-3 text-emerald-600">{w.completedTasks}</td>
                  <td className="py-3 text-amber-600">{w.pendingTasks}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
