import apiClient from './axios'

interface Book {
  id?: number
  isbn: string
  title: string
  author: string
  publisher?: string
  location?: string
  stock: number
  created_at?: string
  updated_at?: string
}

export const bookApi = {
  addBook(book: Book) {
    return apiClient.post<Book>('/api/books', book) as any
  },
  getAllBooks() {
    return apiClient.get<Book[]>('/api/books') as any
  },
  getBookById(id: number) {
    return apiClient.get<Book>(`/api/books/${id}`) as any
  },
  updateBook(id: number, book: Partial<Book>) {
    return apiClient.put<Book>(`/api/books/${id}`, book) as any
  },
  deleteBook(id: number) {
    return apiClient.delete(`/api/books/${id}`) as any
  }
}
