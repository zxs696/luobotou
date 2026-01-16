import request from '../utils/request'

export function getLeaderboard(difficulty = 2, limit = 10) {
  return request({
    url: '/api/leaderboard',
    method: 'get',
    params: { difficulty, limit }
  })
}

export function getUserRank(userId, difficulty = 2) {
  return request({
    url: '/api/leaderboard/rank',
    method: 'get',
    params: { userId, difficulty }
  })
}
