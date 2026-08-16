import axios from 'axios'

export const SESSION_KEY = 'telco.session'

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const rawSession = sessionStorage.getItem(SESSION_KEY)
  if (rawSession) {
    try {
      const { token } = JSON.parse(rawSession) as { token?: string }
      if (token) config.headers.Authorization = `Bearer ${token}`
    } catch {
      sessionStorage.removeItem(SESSION_KEY)
    }
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (axios.isAxiosError(error) && error.response?.status === 401) {
      sessionStorage.removeItem(SESSION_KEY)
      window.dispatchEvent(new Event('telco:unauthorized'))
    }
    return Promise.reject(error)
  },
)
