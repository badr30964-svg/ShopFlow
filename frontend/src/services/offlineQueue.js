import { salesApi } from './shopService'

const STORAGE_KEY = 'shopflow.pendingSales'

export function loadQueue() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : []
  } catch {
    return []
  }
}

export function saveQueue(queue) {
  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(queue))
}

export function enqueue(sale) {
  const queue = loadQueue()
  queue.push(sale)
  saveQueue(queue)
  return queue
}

export function removeFromQueue(clientTransactionId) {
  const queue = loadQueue().filter(
    (item) => item.clientTransactionId !== clientTransactionId,
  )
  saveQueue(queue)
  return queue
}

export async function syncQueue() {
  const queue = loadQueue()
  if (queue.length === 0) {
    return { synced: 0, duplicate: 0, conflicts: [] }
  }
  const results = await salesApi.sync(queue)
  const conflicts = []
  let synced = 0
  let duplicate = 0
  results.forEach((result) => {
    if (result.status === 'SYNCED') {
      synced += 1
      removeFromQueue(result.clientTransactionId)
    } else if (result.status === 'DUPLICATE') {
      duplicate += 1
      removeFromQueue(result.clientTransactionId)
    } else {
      conflicts.push(result)
    }
  })
  return { synced, duplicate, conflicts }
}
