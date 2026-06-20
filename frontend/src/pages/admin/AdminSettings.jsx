import { useEffect, useState } from 'react'
import { adminApi } from '../../api/services'

export default function AdminSettings() {
  const [settings, setSettings] = useState({})
  const [orgName, setOrgName] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    adminApi.getSettings().then((s) => {
      setSettings(s)
      setOrgName(s['organization.name'] || '')
    })
  }, [])

  const save = async (e) => {
    e.preventDefault()
    await adminApi.updateSetting('organization.name', orgName)
    setMessage('Settings saved')
    adminApi.getSettings().then(setSettings)
  }

  return (
    <div className="mx-auto max-w-lg space-y-6">
      <div>
        <h1 className="text-2xl font-bold">System Settings</h1>
        <p className="text-slate-600">Platform-wide configuration (ADMIN only)</p>
      </div>
      <div className="card">
        {message && <p className="mb-4 text-sm text-emerald-600">{message}</p>}
        <form onSubmit={save} className="space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium">Organization name</label>
            <input className="input-field" value={orgName} onChange={(e) => setOrgName(e.target.value)} />
          </div>
          <button type="submit" className="btn-primary">Save</button>
        </form>
        <pre className="mt-6 overflow-auto rounded bg-slate-50 p-3 text-xs text-slate-600">
          {JSON.stringify(settings, null, 2)}
        </pre>
      </div>
    </div>
  )
}
