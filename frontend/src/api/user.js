import http from './http'

export function getMyFavorites() {
  return http.get('/user/favorites')
}

export function getFavoriteStatus(merchantId) {
  return http.get(`/user/favorites/${merchantId}`)
}

export function addFavorite(merchantId) {
  return http.post(`/user/favorites/${merchantId}`)
}

export function removeFavorite(merchantId) {
  return http.delete(`/user/favorites/${merchantId}`)
}

export function getMyReviews(params) {
  return http.get('/user/reviews', { params })
}

export function createReview(payload) {
  return http.post('/user/reviews', payload)
}

export function getReviewLikeStatus(reviewId) {
  return http.get(`/user/reviews/${reviewId}/like`)
}

export function likeReview(reviewId) {
  return http.post(`/user/reviews/${reviewId}/like`)
}

export function unlikeReview(reviewId) {
  return http.delete(`/user/reviews/${reviewId}/like`)
}

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/upload/image', formData)
}
