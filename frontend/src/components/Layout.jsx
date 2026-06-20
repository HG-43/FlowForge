import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard, FolderKanban, CheckSquare, BarChart3,
  Bell, LogOut, Menu, X, Zap, Users, Shield, Settings, Workflow, User,
} from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { useNotifications } from '../hooks/useNotifications'
import { isAdmin, isManagerOrAdmin } from '../utils/roles'

const navItems = [
  { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/projects', icon: FolderKanban, label: 'Projects' },
  { to: '/tasks', icon: CheckSquare, label: 'My Tasks' },
  { to: '/profile', icon: User, label: 'Profile' },
  { to: '/analytics', icon: BarChart3, label: 'Team Analytics', roles: ['MANAGER'] },
  { to: '/workflows', icon: Workflow, label: 'Workflows', roles: ['MANAGER', 'ADMIN'] },
  { to: '/admin/users', icon: Users, label: 'Users', roles: ['ADMIN'] },
  { to: '/admin/audit', icon: Shield, label: 'Audit Logs', roles: ['ADMIN'] },
  { to: '/admin/settings', icon: Settings, label: 'Settings', roles: ['ADMIN'] },
]

export default function Layout() {
  const { user, logout } = useAuth()
  const { unreadCount, notifications, markRead, markAllRead } = useNotifications()
  const navigate = useNavigate()
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [showNotifs, setShowNotifs] = useState(false)

  const filteredNav = navItems.filter((item) => {
    if (!item.roles) return true
    if (item.to === '/analytics' && isAdmin(user)) return false
    return item.roles.includes(user?.role)
  })

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="flex min-h-screen bg-slate-50">
      {sidebarOpen && (
        <div className="fixed inset-0 z-40 bg-black/50 lg:hidden" onClick={() => setSidebarOpen(false)} />
      )}

      <aside className={`fixed inset-y-0 left-0 z-50 w-64 transform bg-slate-900 text-white transition-transform lg:static lg:translate-x-0 ${sidebarOpen ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="flex h-16 items-center gap-2 border-b border-slate-700 px-6">
          <Zap className="h-7 w-7 text-brand-400" />
          <span className="text-xl font-bold">FlowForge</span>
          <button className="ml-auto lg:hidden" onClick={() => setSidebarOpen(false)}>
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="mt-6 space-y-1 px-3">
          {filteredNav.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                  isActive ? 'bg-brand-600 text-white' : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                }`
              }
            >
              <Icon className="h-5 w-5" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="absolute bottom-0 w-full border-t border-slate-700 p-4">
          <p className="mb-1 truncate text-sm text-slate-400">{user?.fullName}</p>
          <span className="mb-3 inline-block rounded bg-slate-800 px-2 py-0.5 text-xs text-brand-300">{user?.role}</span>
          <button onClick={handleLogout} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm text-slate-300 hover:bg-slate-800">
            <LogOut className="h-4 w-4" /> Sign out
          </button>
        </div>
      </aside>

      <div className="flex flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 shadow-sm lg:px-8">
          <button className="lg:hidden" onClick={() => setSidebarOpen(true)}>
            <Menu className="h-6 w-6 text-slate-600" />
          </button>
          <p className="hidden text-lg font-semibold text-slate-800 lg:block">
            Welcome back, {user?.firstName}
            {isManagerOrAdmin(user) && !isAdmin(user) && ' · Manager'}
            {isAdmin(user) && ' · Admin'}
          </p>

          <div className="relative ml-auto">
            <button
              onClick={() => setShowNotifs(!showNotifs)}
              className="relative rounded-lg p-2 text-slate-600 hover:bg-slate-100"
            >
              <Bell className="h-5 w-5" />
              {unreadCount > 0 && (
                <span className="absolute -right-0.5 -top-0.5 flex h-5 w-5 items-center justify-center rounded-full bg-red-500 text-xs font-bold text-white">
                  {unreadCount > 9 ? '9+' : unreadCount}
                </span>
              )}
            </button>

            {showNotifs && (
              <div className="absolute right-0 mt-2 w-80 rounded-xl border border-slate-200 bg-white shadow-xl">
                <div className="flex items-center justify-between border-b px-4 py-3">
                  <span className="font-semibold">Notifications</span>
                  <button onClick={markAllRead} className="text-xs text-brand-600 hover:underline">Mark all read</button>
                </div>
                <div className="max-h-80 overflow-y-auto">
                  {notifications.length === 0 ? (
                    <p className="p-4 text-center text-sm text-slate-500">No notifications</p>
                  ) : (
                    notifications.map((n) => (
                      <button
                        key={n.id}
                        type="button"
                        onClick={() => !n.read && markRead(n.id)}
                        className={`w-full border-b px-4 py-3 text-left text-sm hover:bg-slate-50 ${!n.read ? 'bg-brand-50' : ''}`}
                      >
                        <p className="font-medium text-slate-800">{n.type?.replace(/_/g, ' ')}</p>
                        <p className="text-slate-600">{n.message}</p>
                      </button>
                    ))
                  )}
                </div>
              </div>
            )}
          </div>
        </header>

        <main className="flex-1 p-4 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
