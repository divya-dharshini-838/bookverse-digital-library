package com.bookverse.library;

import com.bookverse.library.entity.Book;
import com.bookverse.library.enums.CopyStatus;
import com.bookverse.library.repository.BookCopyRepository;
import com.bookverse.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class BookVerseRepositoryTest {
    @Autowired private BookRepository bookRepo;
    @Autowired private BookCopyRepository copyRepo;

    @Test
    void flywaySeedsBooksAndCopies() {
        assertThat(bookRepo.count()).isEqualTo(16);
        assertThat(copyRepo.countByBookIdAndStatus(1L, CopyStatus.AVAILABLE)).isEqualTo(3);
    }

    @Test
    void searchFindsMatchingTitleAndDepartment() {
        Page<Book> page = bookRepo.searchBooks("Design", null, "Design", false, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
    }
}
