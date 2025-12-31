package com.library.service;

import com.library.entity.BorrowRecord;
import com.library.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowService {
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private BookService bookService;

    @Transactional
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        if (!bookService.decreaseStock(bookId)) {
            throw new RuntimeException("库存不足");
        }

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUserId(userId);
        borrowRecord.setBookId(bookId);
        borrowRecord.setBorrowDate(LocalDate.now());
        borrowRecord.setDueDate(LocalDate.now().plusDays(30));
        borrowRecord.setStatus(BorrowRecord.Status.BORROWED);

        return borrowRecordRepository.save(borrowRecord);
    }

    @Transactional
    public BorrowRecord returnBook(Long recordId) {
        Optional<BorrowRecord> optionalRecord = borrowRecordRepository.findById(recordId);
        if (optionalRecord.isPresent()) {
            BorrowRecord record = optionalRecord.get();
            if (record.getStatus() != BorrowRecord.Status.BORROWED) {
                throw new RuntimeException("该记录不是借阅状态");
            }

            record.setReturnDate(LocalDate.now());
            record.setStatus(BorrowRecord.Status.RETURNED);
            bookService.increaseStock(record.getBookId());
            return borrowRecordRepository.save(record);
        }
        throw new RuntimeException("借阅记录不存在");
    }

    @Transactional
    public BorrowRecord renewBook(Long recordId) {
        Optional<BorrowRecord> optionalRecord = borrowRecordRepository.findById(recordId);
        if (optionalRecord.isPresent()) {
            BorrowRecord record = optionalRecord.get();
            if (record.getStatus() != BorrowRecord.Status.BORROWED) {
                throw new RuntimeException("该记录不是借阅状态");
            }

            record.setDueDate(record.getDueDate().plusDays(30));
            return borrowRecordRepository.save(record);
        }
        throw new RuntimeException("借阅记录不存在");
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordRepository.findAll();
    }

    public Optional<BorrowRecord> getBorrowRecordById(Long id) {
        return borrowRecordRepository.findById(id);
    }

    public List<BorrowRecord> getBorrowRecordsByUserId(Long userId) {
        return borrowRecordRepository.findByUserId(userId);
    }

    public List<BorrowRecord> getBorrowRecordsByBookId(Long bookId) {
        return borrowRecordRepository.findByBookId(bookId);
    }

    public List<BorrowRecord> getOverdueRecords() {
        List<BorrowRecord> borrowedRecords = borrowRecordRepository.findByStatus(BorrowRecord.Status.BORROWED);
        LocalDate now = LocalDate.now();
        borrowedRecords.forEach(record -> {
            if (record.getDueDate().isBefore(now)) {
                record.setStatus(BorrowRecord.Status.OVERDUE);
                borrowRecordRepository.save(record);
            }
        });
        return borrowRecordRepository.findByStatus(BorrowRecord.Status.OVERDUE);
    }
}
