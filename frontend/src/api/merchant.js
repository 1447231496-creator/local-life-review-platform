import http from './http'

export function getMerchants(params) {
  return http.get('/merchants', { params })
}

export function getMerchantDetail(id) {
  return http.get(`/merchants/${id}`)
}

export function getMerchantReviews(id, params) {
  return http.get(`/merchants/${id}/reviews`, { params })
}
