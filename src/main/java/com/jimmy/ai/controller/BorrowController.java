package com.jimmy.ai.controller;

import com.jimmy.ai.model.BorrowRecord;
import com.jimmy.ai.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @GetMapping
    public ResponseEntity<List<BorrowRecord>> getAllBorrowRecords() {
        return ResponseEntity.ok(borrowService.getAllBorrowRecords());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowRecord>> getBorrowRecordsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowService.getBorrowRecordsByUserId(userId));
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<BorrowRecord>> getActiveBorrowRecordsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowService.getActiveBorrowRecordsByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowRecord> getBorrowRecordById(@PathVariable Long id) {
        return borrowService.getAllBorrowRecords().stream()
                .filter(record -> record.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BorrowRecord> borrowBook(@RequestParam Long userId,
                                                   @RequestParam Long bookId,
                                                   @RequestParam(required = false) Integer borrowDays) {
        BorrowRecord record = borrowService.borrowBook(userId, bookId, borrowDays);
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowRecord> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(borrowService.returnBook(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBorrowRecord(@PathVariable Long id) {
        borrowService.deleteBorrowRecord(id);
        return ResponseEntity.noContent().build();
    }
}