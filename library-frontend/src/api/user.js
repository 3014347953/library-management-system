import request from './request'

export const pageUsers = (params) => request.get('/users', { params })
