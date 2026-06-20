import { FolderKanban, CheckSquare, Clock, AlertTriangle } from 'lucide-react'

export default function DashboardStats({ stats, subtitle }) {
  const cards = [
    { label: 'Projects', value: stats?.totalProjects ?? '—', icon: FolderKanban, color: 'text-brand-600 bg-brand-50' },
    { label: 'Total Tasks', value: stats?.totalTasks ?? '—', icon: CheckSquare, color: 'text-emerald-600 bg-emerald-50' },
    { label: 'Pending', value: stats?.pendingTasks ?? '—', icon: Clock, color: 'text-amber-600 bg-amber-50' },
    { label: 'Overdue', value: stats?.overdueTasks ?? '—', icon: AlertTriangle, color: 'text-red-600 bg-red-50' },
  ]

  return (
    <div>
      {subtitle && <p className="mb-4 text-sm text-slate-500">{subtitle}</p>}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {cards.map(({ label, value, icon: Icon, color }) => (
          <div key={label} className="card flex items-center gap-4">
            <div className={`rounded-lg p-3 ${color}`}>
              <Icon className="h-6 w-6" />
            </div>
            <div>
              <p className="text-sm text-slate-500">{label}</p>
              <p className="text-2xl font-bold">{value}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
