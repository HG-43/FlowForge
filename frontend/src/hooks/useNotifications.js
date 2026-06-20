import { useEffect, useState, useCallback } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { notificationApi } from '../api/services'
import { useAuth } from '../context/AuthContext'

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/api/ws'

export function useNotifications() {
  const { user, isAuthenticated } = useAuth()
  const [notifications, setNotifications] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)

  const fetchNotifications = useCallback(async () => {
    if (!isAuthenticated) return
    try {
      const [list, count] = await Promise.all([
        notificationApi.list({ page: 0, size: 20 }),
        notificationApi.unreadCount(),
      ])
      setNotifications(list.content || [])
      setUnreadCount(count)
    } catch {
      /* ignore */
    }
  }, [isAuthenticated])

  useEffect(() => {
    fetchNotifications()
  }, [fetchNotifications])

  useEffect(() => {
    if (!isAuthenticated) return

    const client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: {
        Authorization: `Bearer ${localStorage.getItem('token')}`,
      },
      onConnect: () => {
        client.subscribe('/user/queue/notifications', (message) => {
          const notification = JSON.parse(message.body)
          setNotifications((prev) => [notification, ...prev])
          setUnreadCount((c) => c + 1)
        })
      },
      reconnectDelay: 5000,
    })

    client.activate()
    return () => client.deactivate()
  }, [isAuthenticated])

  const markRead = async (id) => {
    await notificationApi.markRead(id)
    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, read: true } : n))
    )
    setUnreadCount((c) => Math.max(0, c - 1))
  }

  const markAllRead = async () => {
    await notificationApi.markAllRead()
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })))
    setUnreadCount(0)
  }

  return { notifications, unreadCount, fetchNotifications, markRead, markAllRead }
}
