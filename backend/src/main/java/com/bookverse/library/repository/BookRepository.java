package com.bookverse.library.repository;

import com.bookverse.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);
    Optional<Book> findByIsbn(String isbn);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    Optional<Book> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    List<Book> findByIdIn(List<Long> ids);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    List<Book> findTop8ByFeaturedTrueOrderByIdAsc();

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    List<Book> findTop6ByOrderByCreatedAtDescIdDesc();

    @Query("SELECT DISTINCT b.department FROM Book b ORDER BY b.department ASC")
    List<String> findDepartments();

    @Query(value = """
        SELECT DISTINCT b FROM Book b
        LEFT JOIN b.authors a
        LEFT JOIN b.categories c
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.publisher) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:department IS NULL OR :department = '' OR LOWER(b.department) = LOWER(:department))
          AND (:availableOnly = false OR EXISTS (
               SELECT 1 FROM BookCopy bc WHERE bc.book = b AND bc.status = com.bookverse.library.enums.CopyStatus.AVAILABLE
          ))
    """, countQuery = """
        SELECT COUNT(DISTINCT b) FROM Book b
        LEFT JOIN b.authors a
        LEFT JOIN b.categories c
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.publisher) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:department IS NULL OR :department = '' OR LOWER(b.department) = LOWER(:department))
          AND (:availableOnly = false OR EXISTS (
               SELECT 1 FROM BookCopy bc WHERE bc.book = b AND bc.status = com.bookverse.library.enums.CopyStatus.AVAILABLE
          ))
    """)
    Page<Book> searchBooks(@Param("q") String q,
                           @Param("categoryId") Long categoryId,
                           @Param("department") String department,
                           @Param("availableOnly") boolean availableOnly,
                           Pageable pageable);
}
