import request from './request'

export const submitBorrow = (data) => request.post('/borrows', data)
export const pageBorrows = (params) => request.get('/borrows', { params })
export const getBorrow = (id) => request.get('/borrows/' + id)
export const approveBorrow = (id) => request.put('/borrows/' + id + '/approve')
export const rejectBorrow = (id) => request.put('/borrows/' + id + '/reject')
export const returnBorrow = (id) => request.put('/borrows/' + id + '/return')
export const cancelBorrow = (id) => request.put('/borrows/' + id + '/cancel')
export const markOverdue = () => request.put('/borrows/mark-overdue')
