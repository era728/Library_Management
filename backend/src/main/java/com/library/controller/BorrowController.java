package com.library.controller;

import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;

    @PostMapping
    public ResponseEntity<BorrowRecord> borrowBook(@RequestBody Map<String, Long> borrowRequest) {
        try {
            Long userId = borrowRequest.get("userId");
            Long bookId = borrowRequest.get("bookId");
            BorrowRecord borrowRecord = borrowService.borrowBook(userId, bookId);
            return new ResponseEntity<>(borrowRecord, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowRecord> returnBook(@PathVariable Long id) {
        try {
            BorrowRecord returnedRecord = borrowService.returnBook(id);
            return new ResponseEntity<>(returnedRecord, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}/renew")
    public ResponseEntity<BorrowRecord> renewBook(@PathVariable Long id) {
        try {
            BorrowRecord renewedRecord = borrowService.renewBook(id);
            return new ResponseEntity<>(renewedRecord, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<List<BorrowRecord>> getAllBorrowRecords() {
        List<BorrowRecord> records = borrowService.getAllBorrowRecords();
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowRecord> getBorrowRecordById(@PathVariable Long id) {
        Optional<BorrowRecord> record = borrowService.getBorrowRecordById(id);
        return record.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowRecord>> getBorrowRecordsByUserId(@PathVariable Long userId) {
        List<BorrowRecord> records = borrowService.getBorrowRecordsByUserId(userId);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowRecord>> getOverdueRecords() {
        List<BorrowRecord> overdueRecords = borrowService.getOverdueRecords();
        return new ResponseEntity<>(overdueRecords, HttpStatus.OK);
    }
}
