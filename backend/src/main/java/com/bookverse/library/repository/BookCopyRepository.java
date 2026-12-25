package com.bookverse.library.repository;

import com.bookverse.library.entity.BookCopy;
import com.bookverse.library.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    Optional<BookCopy> findByBarcodeIgnoreCase(String barcode);
    boolean existsByBarcodeIgnoreCase(String barcode);
    long countByStatus(CopyStatus status);
    long countByBookIdAndStatus(Long bookId, CopyStatus status);
    boolean existsByBookIdAndStatus(Long bookId, CopyStatus status);
}
