import request from '../utils/request'

export function submitScore(data) {
  return request({
    url: '/api/game/submit',
    method: 'post',
    data
  })
}

export function getGameHistory(page = 1, pageSize = 10) {
  return request({
    url: '/api/game/history',
    method: 'get',
    params: { page, pageSize }
  })
}

export function getGameHistoryCount() {
  return request({
    url: '/api/game/history/count',
    method: 'get'
  })
}

export function getGameConfig(difficulty = 2) {
  return request({
    url: '/api/game/config',
    method: 'get',
    params: { difficulty }
  })
}

export function updateGameConfig(data) {
  return request({
    url: '/api/game/config',
    method: 'put',
    data
  })
}
