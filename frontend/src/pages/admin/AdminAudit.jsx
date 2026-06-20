import { useEffect, useState } from 'react'
import { adminApi } from '../../api/services'

export default function AdminAudit() {
  const [logs, setLogs] = useState([])

  useEffect(() => {
    adminApi.auditLogs({ page: 0, size: 50 }).then((res) => setLogs(res.content || []))
  }, [])

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Audit Logs</h1>
        <p className="text-slate-600">System activity and administrative actions</p>
      </div>
      <div className="card space-y-3">
        {logs.length === 0 ? (
          <p className="text-sm text-slate-500">No audit entries yet</p>
        ) : (
          logs.map((log) => (
            <div key={log.id} className="rounded-lg border p-3 text-sm">
              <div className="flex flex-wrap justify-between gap-2">
                <span className="font-semibold text-slate-800">{log.action}</span>
                <span className="text-xs text-slate-500">{new Date(log.createdAt).toLocaleString()}</span>
              </div>
              <p className="text-slate-600">{log.details}</p>
              <p className="text-xs text-slate-400">By {log.actorName}</p>
            </div>
          ))
        )}
      </div>
    </div>
  )
}
