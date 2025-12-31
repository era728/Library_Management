import apiClient from './axios'

interface BorrowRecord {
  id?: number
  user_id: number
  book_id: number
  borrow_date: string
  due_date: string
  return_date?: string
  status: 'BORROWED' | 'RETURNED' | 'OVERDUE'
  created_at?: string
}

interface BorrowRequest {
  userId: number
  bookId: number
}

export const borrowApi = {
  borrowBook(borrowRequest: BorrowRequest) {
    return apiClient.post<BorrowRecord>('/api/borrow', borrowRequest) as any
  },
  returnBook(id: number) {
    return apiClient.put<BorrowRecord>(`/api/borrow/${id}/return`, {}) as any
  },
  renewBook(id: number) {
    return apiClient.put<BorrowRecord>(`/api/borrow/${id}/renew`, {}) as any
  },
  getAllBorrowRecords() {
    return apiClient.get<BorrowRecord[]>('/api/borrow') as any
  },
  getBorrowRecordById(id: number) {
    return apiClient.get<BorrowRecord>(`/api/borrow/${id}`) as any
  },
  getBorrowRecordsByUserId(userId: number) {
    return apiClient.get<BorrowRecord[]>(`/api/borrow/user/${userId}`) as any
  },
  getOverdueRecords() {
    return apiClient.get<BorrowRecord[]>('/api/borrow/overdue') as any
  }
}
