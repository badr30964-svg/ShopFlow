import { request } from './apiClient'

export function login(email, password) {
  return request('/auth/login', {
    method: 'POST',
    body: { email, password },
    auth: false,
  })
}

export function refresh(refreshToken) {
  return request('/auth/refresh', {
    method: 'POST',
    body: { refreshToken },
    auth: false,
  })
}

export function logout(refreshToken) {
  return request('/auth/logout', {
    method: 'POST',
    body: { refreshToken },
    auth: false,
  })
}
