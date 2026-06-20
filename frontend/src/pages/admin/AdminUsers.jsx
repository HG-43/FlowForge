import { useEffect, useState } from 'react'
import { adminApi } from '../../api/services'

export default function AdminUsers() {
  const [users, setUsers] = useState([])

  const load = () => adminApi.listUsers().then(setUsers)

  useEffect(() => { load() }, [])

  const changeRole = async (id, role) => {
    await adminApi.updateRole(id, role)
    load()
  }

  const toggleActive = async (user) => {
    if (user.active) await adminApi.suspend(user.id)
    else await adminApi.activate(user.id)
    load()
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">User Management</h1>
        <p className="text-slate-600">Promote/demote between EMPLOYEE and MANAGER, suspend accounts</p>
      </div>
      <div className="card overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b text-left text-slate-500">
              <th className="pb-3">Name</th>
              <th className="pb-3">Email</th>
              <th className="pb-3">Role</th>
              <th className="pb-3">Status</th>
              <th className="pb-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id} className="border-b border-slate-100">
                <td className="py-3 font-medium">{u.fullName}</td>
                <td className="py-3">{u.email}</td>
                <td className="py-3">
                  {u.role === 'ADMIN' ? (
                    <span className="rounded bg-slate-100 px-2 py-0.5 text-xs">ADMIN</span>
                  ) : (
                    <select
                      className="input-field w-auto text-xs"
                      value={u.role}
                      onChange={(e) => changeRole(u.id, e.target.value)}
                    >
                      <option value="EMPLOYEE">EMPLOYEE</option>
                      <option value="MANAGER">MANAGER</option>
                    </select>
                  )}
                </td>
                <td className="py-3">
                  <span className={u.active ? 'text-emerald-600' : 'text-red-600'}>
                    {u.active ? 'Active' : 'Suspended'}
                  </span>
                </td>
                <td className="py-3">
                  {u.role !== 'ADMIN' && (
                    <button type="button" className="btn-secondary text-xs" onClick={() => toggleActive(u)}>
                      {u.active ? 'Suspend' : 'Activate'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
