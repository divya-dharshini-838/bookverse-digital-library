package com.bookverse.library.repository;

import com.bookverse.library.entity.Loan;
import com.bookverse.library.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByMemberIdAndStatus(Long memberId, LoanStatus status);
    long countByStatus(LoanStatus status);
    Optional<Loan> findByCopyBarcodeIgnoreCaseAndStatus(String barcode, LoanStatus status);
    List<Loan> findByMemberIdOrderByIssuedOnDescIdDesc(Long memberId);
    List<Loan> findByMemberIdAndStatusOrderByDueOnAsc(Long memberId, LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.status = com.bookverse.library.enums.LoanStatus.ACTIVE ORDER BY l.dueOn ASC")
    Page<Loan> findActiveLoans(Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.status = com.bookverse.library.enums.LoanStatus.ACTIVE AND l.dueOn < :today ORDER BY l.dueOn ASC")
    Page<Loan> findOverdueLoans(@Param("today") LocalDate today, Pageable pageable);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = com.bookverse.library.enums.LoanStatus.ACTIVE AND l.dueOn < :today")
    long countOverdueLoans(@Param("today") LocalDate today);

    Page<Loan> findAllByOrderByIssuedOnDescIdDesc(Pageable pageable);

    @Query("""
        SELECT l.copy.book.id, l.copy.book.title, l.copy.book.isbn, l.copy.book.department, COUNT(l)
        FROM Loan l
        GROUP BY l.copy.book.id, l.copy.book.title, l.copy.book.isbn, l.copy.book.department
        ORDER BY COUNT(l) DESC
    """)
    List<Object[]> findTopBorrowed(Pageable pageable);
}
