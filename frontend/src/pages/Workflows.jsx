import { useEffect, useState } from 'react'
import { workflowApi } from '../api/services'

const TRIGGERS = ['TASK_OVERDUE', 'TASK_COMPLETED', 'DEADLINE_REMINDER', 'TASK_ASSIGNED']
const ACTIONS = ['SEND_NOTIFICATION', 'NOTIFY_MANAGER', 'ESCALATE']

export default function Workflows() {
  const [rules, setRules] = useState([])
  const [form, setForm] = useState({ name: '', triggerType: TRIGGERS[0], actionType: ACTIONS[0], description: '' })

  const load = () => workflowApi.list().then(setRules)
  useEffect(() => { load() }, [])

  const handleCreate = async (e) => {
    e.preventDefault()
    await workflowApi.create(form)
    setForm({ name: '', triggerType: TRIGGERS[0], actionType: ACTIONS[0], description: '' })
    load()
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Workflow Automation</h1>
        <p className="text-slate-600">Configure rules for reminders and status-triggered actions</p>
      </div>

      <div className="card">
        <h2 className="mb-4 font-semibold">New rule</h2>
        <form onSubmit={handleCreate} className="grid gap-4 sm:grid-cols-2">
          <input className="input-field sm:col-span-2" placeholder="Rule name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
          <select className="input-field" value={form.triggerType} onChange={(e) => setForm({ ...form, triggerType: e.target.value })}>
            {TRIGGERS.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
          <select className="input-field" value={form.actionType} onChange={(e) => setForm({ ...form, actionType: e.target.value })}>
            {ACTIONS.map((a) => <option key={a} value={a}>{a}</option>)}
          </select>
          <textarea className="input-field sm:col-span-2" rows={2} placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <button type="submit" className="btn-primary sm:col-span-2">Add rule</button>
        </form>
      </div>

      <div className="space-y-3">
        {rules.map((r) => (
          <div key={r.id} className="card flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="font-medium">{r.name}</p>
              <p className="text-sm text-slate-500">{r.triggerType} → {r.actionType}</p>
            </div>
            <span className={`text-xs ${r.enabled ? 'text-emerald-600' : 'text-slate-400'}`}>{r.enabled ? 'Enabled' : 'Disabled'}</span>
          </div>
        ))}
      </div>
    </div>
  )
}
