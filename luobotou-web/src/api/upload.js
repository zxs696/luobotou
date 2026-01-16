import request from '../utils/request'

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/api/upload/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deleteAvatar(filename) {
  return request({
    url: '/api/upload/avatar',
    method: 'delete',
    params: { filename }
  })
}

// 获取头像图片（返回 Blob）
export function getAvatarBlob(filename) {
  return request({
    url: `/api/upload/avatar/${filename}`,
    method: 'get',
    responseType: 'blob'
  })
}
