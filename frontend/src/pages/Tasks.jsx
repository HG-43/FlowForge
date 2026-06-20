import { useEffect, useState } from 'react'
import { commentApi, attachmentApi, taskApi } from '../api/services'
import StatusBadge from '../components/StatusBadge'

export default function Tasks() {
  const [tasks, setTasks] = useState([])
  const [selected, setSelected] = useState(null)
  const [comments, setComments] = useState([])
  const [attachments, setAttachments] = useState([])
  const [newComment, setNewComment] = useState('')

  useEffect(() => {
    taskApi.myTasks({ page: 0, size: 50 }).then((res) => setTasks(res.content || []))
  }, [])

  const openTask = async (task) => {
    setSelected(task)
    const [c, a] = await Promise.all([
      commentApi.list(task.id, { page: 0, size: 20 }),
      attachmentApi.list(task.id),
    ])
    setComments(c.content || [])
    setAttachments(a || [])
  }

  const addComment = async (e) => {
    e.preventDefault()
    if (!newComment.trim() || !selected) return
    await commentApi.add(selected.id, { content: newComment })
    setNewComment('')
    openTask(selected)
  }

  const uploadFile = async (e) => {
    const file = e.target.files?.[0]
    if (!file || !selected) return
    await attachmentApi.upload(selected.id, file)
    openTask(selected)
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">My Tasks</h1>
        <p className="text-slate-600">Tasks assigned to you</p>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="space-y-3">
          {tasks.map((t) => (
            <button
              key={t.id}
              onClick={() => openTask(t)}
              className={`card w-full text-left transition ${selected?.id === t.id ? 'ring-2 ring-brand-500' : 'hover:shadow-md'}`}
            >
              <div className="flex items-center justify-between">
                <h3 className="font-medium">{t.title}</h3>
                <StatusBadge value={t.status} />
              </div>
              <p className="mt-1 text-sm text-slate-500">{t.projectName}</p>
            </button>
          ))}
        </div>

        {selected && (
          <div className="card space-y-4">
            <h2 className="text-lg font-semibold">{selected.title}</h2>
            <p className="text-slate-600">{selected.description}</p>
            <div className="flex gap-2">
              <StatusBadge value={selected.priority} />
              <StatusBadge value={selected.status} />
            </div>

            <div>
              <h3 className="mb-2 font-medium">Comments</h3>
              <div className="mb-3 max-h-40 space-y-2 overflow-y-auto">
                {comments.map((c) => (
                  <div key={c.id} className="rounded-lg bg-slate-50 p-3 text-sm">
                    <p className="font-medium text-slate-700">{c.author?.fullName}</p>
                    <p>{c.content}</p>
                  </div>
                ))}
              </div>
              <form onSubmit={addComment} className="flex gap-2">
                <input className="input-field flex-1" placeholder="Add a comment..." value={newComment} onChange={(e) => setNewComment(e.target.value)} />
                <button type="submit" className="btn-primary">Post</button>
              </form>
            </div>

            <div>
              <h3 className="mb-2 font-medium">Attachments</h3>
              <ul className="mb-2 space-y-1 text-sm">
                {attachments.map((a) => (
                  <li key={a.id}>
                    <a href={a.fileUrl} target="_blank" rel="noreferrer" className="text-brand-600 hover:underline">{a.fileName}</a>
                  </li>
                ))}
              </ul>
              <input type="file" onChange={uploadFile} className="text-sm" />
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
