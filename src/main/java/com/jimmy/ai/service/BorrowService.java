package com.jimmy.ai.service;

import com.jimmy.ai.model.Book;
import com.jimmy.ai.model.BorrowRecord;
import com.jimmy.ai.model.User;
import com.jimmy.ai.repository.BorrowRecordRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final UserService userService;
    private final BookService bookService;

    private static final int DEFAULT_BORROW_DAYS = 30;

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordRepository.findAll();
    }

    public List<BorrowRecord> getBorrowRecordsByUserId(Long userId) {
        return borrowRecordRepository.findByUserId(userId);
    }

    public List<BorrowRecord> getActiveBorrowRecordsByUserId(Long userId) {
        return borrowRecordRepository.findActiveBorrowsByUser(userId);
    }

    @Transactional
    public BorrowRecord borrowBook(Long userId, Long bookId, Integer borrowDays) {
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Book book = bookService.getBookById(bookId)
                .orElseThrow(() -> new RuntimeException("图书不存在"));

        if (book.getQuantity() <= 0) {
            throw new RuntimeException("图书库存不足");
        }

        Integer days = borrowDays != null ? borrowDays : DEFAULT_BORROW_DAYS;
        LocalDateTime borrowDate = LocalDateTime.now();
        LocalDateTime dueDate = borrowDate.plusDays(days);

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowDate(borrowDate);
        record.setDueDate(dueDate);
        record.setReturned(false);

        bookService.decreaseAvailable(bookId);

        return borrowRecordRepository.save(record);
    }

    @Transactional
    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("借阅记录不存在"));

        if (record.getReturned()) {
            throw new RuntimeException("图书已归还");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setReturned(true);

        bookService.increaseAvailable(record.getBook().getId());

        return borrowRecordRepository.save(record);
    }

    @Transactional
    public void deleteBorrowRecord(Long id) {
        borrowRecordRepository.deleteById(id);
    }
}