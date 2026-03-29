const STORAGE_KEY = 'library_user'

export function saveUser(user) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
}

export function getUser() {
  const data = localStorage.getItem(STORAGE_KEY)
  if (!data) return null
  try {
    return JSON.parse(data)
  } catch {
    return null
  }
}

export function removeUser() {
  localStorage.removeItem(STORAGE_KEY)
}

export function getBasicAuthHeader() {
  const user = getUser()
  if (user && user.username && user.password) {
    const base64 = btoa(`${user.username}:${user.password}`)
    return `Basic ${base64}`
  }
  return null
}