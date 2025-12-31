package com.library.service;

import com.library.entity.Book;
import com.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddBook() {
        // 准备测试数据
        Book book = new Book();
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("978-3-16-148410-0");
        book.setStock(5);

        Book savedBook = new Book();
        savedBook.setId(1L);
        savedBook.setTitle("Test Book");
        savedBook.setAuthor("Test Author");
        savedBook.setIsbn("978-3-16-148410-0");
        savedBook.setStock(5);

        // 模拟依赖
        when(bookRepository.save(book)).thenReturn(savedBook);

        // 执行测试
        Book result = bookService.addBook(book);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Book", result.getTitle());
        assertEquals("Test Author", result.getAuthor());
        assertEquals("978-3-16-148410-0", result.getIsbn());
        assertEquals(5, result.getStock());

        // 验证调用
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testGetAllBooks() {
        // 准备测试数据
        List<Book> books = new ArrayList<>();
        Book book1 = new Book();
        book1.setId(1L);
        book1.setTitle("Book 1");
        books.add(book1);

        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Book 2");
        books.add(book2);

        // 模拟依赖
        when(bookRepository.findAll()).thenReturn(books);

        // 执行测试
        List<Book> result = bookService.getAllBooks();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Book 1", result.get(0).getTitle());
        assertEquals("Book 2", result.get(1).getTitle());

        // 验证调用
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookById_Success() {
        // 准备测试数据
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("978-3-16-148410-0");

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        // 执行测试
        Optional<Book> result = bookService.getBookById(bookId);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals(bookId, result.get().getId());
        assertEquals("Test Book", result.get().getTitle());

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
    }

    @Test
    void testGetBookById_NotFound() {
        // 准备测试数据
        Long bookId = 999L;

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        // 执行测试
        Optional<Book> result = bookService.getBookById(bookId);

        // 验证结果
        assertFalse(result.isPresent());

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
    }

    @Test
    void testGetBookByIsbn_Success() {
        // 准备测试数据
        String isbn = "978-3-16-148410-0";
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setIsbn(isbn);

        // 模拟依赖
        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.of(book));

        // 执行测试
        Optional<Book> result = bookService.getBookByIsbn(isbn);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals(isbn, result.get().getIsbn());
        assertEquals("Test Book", result.get().getTitle());

        // 验证调用
        verify(bookRepository, times(1)).findByIsbn(isbn);
    }

    @Test
    void testGetBookByIsbn_NotFound() {
        // 准备测试数据
        String isbn = "invalid-isbn";

        // 模拟依赖
        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());

        // 执行测试
        Optional<Book> result = bookService.getBookByIsbn(isbn);

        // 验证结果
        assertFalse(result.isPresent());

        // 验证调用
        verify(bookRepository, times(1)).findByIsbn(isbn);
    }

    @Test
    void testUpdateBook() {
        // 准备测试数据
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Updated Book");
        book.setAuthor("Updated Author");
        book.setIsbn("978-3-16-148410-0");
        book.setStock(3);

        Book updatedBook = new Book();
        updatedBook.setId(1L);
        updatedBook.setTitle("Updated Book");
        updatedBook.setAuthor("Updated Author");
        updatedBook.setIsbn("978-3-16-148410-0");
        updatedBook.setStock(3);

        // 模拟依赖
        when(bookRepository.save(book)).thenReturn(updatedBook);

        // 执行测试
        Book result = bookService.updateBook(book);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated Book", result.getTitle());
        assertEquals("Updated Author", result.getAuthor());
        assertEquals(3, result.getStock());

        // 验证调用
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testDeleteBook() {
        // 准备测试数据
        Long bookId = 1L;

        // 执行测试
        bookService.deleteBook(bookId);

        // 验证调用
        verify(bookRepository, times(1)).deleteById(bookId);
    }

    @Test
    void testDecreaseStock_Success() {
        // 准备测试数据
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Test Book");
        book.setStock(5);

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        // 执行测试
        boolean result = bookService.decreaseStock(bookId);

        // 验证结果
        assertTrue(result);
        assertEquals(4, book.getStock());

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testDecreaseStock_InsufficientStock() {
        // 准备测试数据
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Test Book");
        book.setStock(0);

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        // 执行测试
        boolean result = bookService.decreaseStock(bookId);

        // 验证结果
        assertFalse(result);
        assertEquals(0, book.getStock());

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testDecreaseStock_BookNotFound() {
        // 准备测试数据
        Long bookId = 999L;

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        // 执行测试
        boolean result = bookService.decreaseStock(bookId);

        // 验证结果
        assertFalse(result);

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testIncreaseStock_Success() {
        // 准备测试数据
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Test Book");
        book.setStock(5);

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        // 执行测试
        boolean result = bookService.increaseStock(bookId);

        // 验证结果
        assertTrue(result);
        assertEquals(6, book.getStock());

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testIncreaseStock_BookNotFound() {
        // 准备测试数据
        Long bookId = 999L;

        // 模拟依赖
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        // 执行测试
        boolean result = bookService.increaseStock(bookId);

        // 验证结果
        assertFalse(result);

        // 验证调用
        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));
    }


}
