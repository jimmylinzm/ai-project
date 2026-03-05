package com.jimmy.ai.repository;

import com.jimmy.ai.model.BorrowRecord;
import com.jimmy.ai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUser(User user);

    List<BorrowRecord> findByUserId(Long userId);

    List<BorrowRecord> findByReturnedFalse();

    @Query("SELECT br FROM BorrowRecord br WHERE br.returned = false")
    List<BorrowRecord> findActiveBorrowsByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(br) FROM BorrowRecord br WHERE br.book.id = :bookId AND br.returned = false")
    int countActiveBorrowsByBook(@Param("bookId") Long bookId);
}