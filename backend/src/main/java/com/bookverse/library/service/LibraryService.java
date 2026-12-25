package com.bookverse.library.service;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.entity.*;
import com.bookverse.library.enums.*;
import com.bookverse.library.exception.BookVerseException;
import com.bookverse.library.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LibraryService {
    private final BookRepository bookRepo;
    private final BookCopyRepository copyRepo;
    private final AuthorRepository authorRepo;
    private final CategoryRepository categoryRepo;
    private final MemberRepository memberRepo;
    private final ReservationRepository resRepo;

    public LibraryService(BookRepository bookRepo, BookCopyRepository copyRepo, AuthorRepository authorRepo,
                          CategoryRepository categoryRepo, MemberRepository memberRepo, ReservationRepository resRepo) {
        this.bookRepo = bookRepo;
        this.copyRepo = copyRepo;
        this.authorRepo = authorRepo;
        this.categoryRepo = categoryRepo;
        this.memberRepo = memberRepo;
        this.resRepo = resRepo;
    }

    @Transactional(readOnly = true)
    public LandingDataDto getLandingData() {
        List<BookDto> featured = bookRepo.findTop8ByFeaturedTrueOrderByIdAsc().stream().map(this::toBookDto).toList();
        List<CategoryDto> cats = categoryRepo.findAllByOrderByNameAsc().stream().map(this::toCatDto).toList();
        return new LandingDataDto(bookRepo.count(), copyRepo.count(), categoryRepo.count(), memberRepo.count(), featured, cats);
    }

    @Transactional(readOnly = true)
    public Page<BookDto> searchBooks(String q, Long categoryId, String department, boolean availableOnly, Pageable pageable) {
        Page<Book> page = bookRepo.searchBooks(q, categoryId, department, availableOnly, pageable);
        if (page.isEmpty()) return Page.empty(pageable);
        List<Long> ids = page.getContent().stream().map(Book::getId).toList();
        Map<Long, Book> map = bookRepo.findByIdIn(ids).stream().collect(Collectors.toMap(Book::getId, Function.identity()));
        List<BookDto> dtos = ids.stream().map(map::get).filter(Objects::nonNull).map(this::toBookDto).toList();
        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public BookDetailDto getBookDetail(Long id) {
        Book b = bookRepo.findDetailedById(id)
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Book not found"));
        List<BookCopyDto> copies = b.getCopies().stream()
                .sorted(Comparator.comparing(BookCopy::getBarcode))
                .map(c -> new BookCopyDto(c.getId(), b.getId(), c.getBarcode(), c.getStatus(), c.getItemCondition(), c.getAcquiredOn()))
                .toList();
        long avail = copies.stream().filter(c -> c.status() == CopyStatus.AVAILABLE).count();
        long waiting = resRepo.countByBookIdAndStatusIn(id, List.of(ReservationStatus.WAITING, ReservationStatus.HELD));
        return new BookDetailDto(
                b.getId(), b.getIsbn(), b.getTitle(), b.getSubtitle(), b.getPublisher(), b.getPublicationYear(),
                b.getDepartment(), b.getLanguage(), b.getShelfCode(), b.getCoverColor(), b.getCoverAccent(),
                b.getDescription(), b.isFeatured(), b.getCreatedAt(),
                b.getAuthors().stream().sorted(Comparator.comparing(Author::getName)).map(a -> new AuthorDto(a.getId(), a.getName(), a.getBio())).toList(),
                b.getCategories().stream().sorted(Comparator.comparing(Category::getName)).map(this::toCatDto).toList(),
                copies, copies.size(), avail, waiting
        );
    }

    public List<String> getDepartments() { return bookRepo.findDepartments(); }

    @Transactional
    public BookDetailDto createBook(BookRequest req) {
        if (bookRepo.existsByIsbn(req.isbn().trim())) {
            throw new BookVerseException(HttpStatus.CONFLICT, "A book with this ISBN already exists.");
        }
        Book b = new Book();
        applyBook(b, req);
        return getBookDetail(bookRepo.save(b).getId());
    }

    @Transactional
    public BookDetailDto updateBook(Long id, BookRequest req) {
        Book b = bookRepo.findById(id).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Book not found"));
        bookRepo.findByIsbn(req.isbn().trim()).ifPresent(other -> {
            if (!other.getId().equals(id)) throw new BookVerseException(HttpStatus.CONFLICT, "Another book uses this ISBN.");
        });
        applyBook(b, req);
        bookRepo.save(b);
        return getBookDetail(id);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book b = bookRepo.findById(id).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Book not found"));
        if (copyRepo.existsByBookIdAndStatus(id, CopyStatus.ON_LOAN)) {
            throw new BookVerseException(HttpStatus.CONFLICT, "Cannot delete a book with active loans.");
        }
        bookRepo.delete(b);
    }

    @Transactional
    public BookCopyDto addCopy(Long bookId, AddCopyRequest req) {
        Book b = bookRepo.findById(bookId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Book not found"));
        String code = req.barcode().trim().toUpperCase();
        if (copyRepo.existsByBarcodeIgnoreCase(code)) {
            throw new BookVerseException(HttpStatus.CONFLICT, "Barcode already exists: " + code);
        }
        BookCopy c = new BookCopy();
        c.setBook(b);
        c.setBarcode(code);
        c.setItemCondition(req.itemCondition() != null ? req.itemCondition() : ItemCondition.NEW);
        c.setStatus(c.getItemCondition() == ItemCondition.DAMAGED ? CopyStatus.DAMAGED : CopyStatus.AVAILABLE);
        c.setAcquiredOn(LocalDate.now());
        BookCopy saved = copyRepo.save(c);
        return new BookCopyDto(saved.getId(), b.getId(), saved.getBarcode(), saved.getStatus(), saved.getItemCondition(), saved.getAcquiredOn());
    }

    @Transactional
    public BookCopyDto updateCopy(String barcode, UpdateCopyRequest req) {
        BookCopy c = copyRepo.findByBarcodeIgnoreCase(barcode.trim())
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Copy not found"));
        if (req.itemCondition() != null) c.setItemCondition(req.itemCondition());
        if (req.status() != null) c.setStatus(req.status());
        BookCopy saved = copyRepo.save(c);
        return new BookCopyDto(saved.getId(), saved.getBook().getId(), saved.getBarcode(), saved.getStatus(), saved.getItemCondition(), saved.getAcquiredOn());
    }

    // Authors
    public List<AuthorDto> listAuthors(String q) {
        List<Author> list = (q == null || q.isBlank()) ? authorRepo.findAllByOrderByNameAsc() : authorRepo.findByNameContainingIgnoreCaseOrderByNameAsc(q.trim());
        return list.stream().map(a -> new AuthorDto(a.getId(), a.getName(), a.getBio())).toList();
    }

    @Transactional
    public AuthorDto saveAuthor(Long id, AuthorRequest req) {
        Author a = (id == null) ? new Author() : authorRepo.findById(id).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Author not found"));
        a.setName(req.name().trim());
        a.setBio(req.bio());
        Author s = authorRepo.save(a);
        return new AuthorDto(s.getId(), s.getName(), s.getBio());
    }

    @Transactional
    public void deleteAuthor(Long id) { authorRepo.deleteById(id); }

    // Categories
    public List<CategoryDto> listCategories() { return categoryRepo.findAllByOrderByNameAsc().stream().map(this::toCatDto).toList(); }

    @Transactional
    public CategoryDto saveCategory(Long id, CategoryRequest req) {
        Category c = (id == null) ? new Category() : categoryRepo.findById(id).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Category not found"));
        c.setName(req.name().trim());
        c.setSlug(req.name().trim().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", ""));
        c.setDescription(req.description());
        if (req.accentColor() != null && !req.accentColor().isBlank()) c.setAccentColor(req.accentColor());
        if (req.iconName() != null && !req.iconName().isBlank()) c.setIconName(req.iconName());
        return toCatDto(categoryRepo.save(c));
    }

    @Transactional
    public void deleteCategory(Long id) { categoryRepo.deleteById(id); }

    private void applyBook(Book b, BookRequest req) {
        b.setIsbn(req.isbn().trim());
        b.setTitle(req.title().trim());
        b.setSubtitle(req.subtitle());
        b.setPublisher(req.publisher().trim());
        b.setPublicationYear(req.publicationYear());
        b.setDepartment(req.department().trim());
        b.setLanguage(req.language().trim());
        b.setShelfCode(req.shelfCode().trim());
        b.setCoverColor(req.coverColor() != null && !req.coverColor().isBlank() ? req.coverColor() : "#34265C");
        b.setCoverAccent(req.coverAccent() != null && !req.coverAccent().isBlank() ? req.coverAccent() : "#F9C74F");
        b.setDescription(req.description());
        b.setFeatured(req.featured());
        b.setAuthors(new HashSet<>(authorRepo.findAllById(req.authorIds())));
        b.setCategories(new HashSet<>(categoryRepo.findAllById(req.categoryIds())));
    }

    public BookDto toBookDto(Book b) {
        long total = b.getCopies().size();
        long avail = b.getCopies().stream().filter(c -> c.getStatus() == CopyStatus.AVAILABLE).count();
        return new BookDto(
                b.getId(), b.getIsbn(), b.getTitle(), b.getSubtitle(), b.getPublisher(), b.getPublicationYear(),
                b.getDepartment(), b.getLanguage(), b.getShelfCode(), b.getCoverColor(), b.getCoverAccent(),
                b.getDescription(), b.isFeatured(), b.getCreatedAt(),
                b.getAuthors().stream().sorted(Comparator.comparing(Author::getName)).map(a -> new AuthorDto(a.getId(), a.getName(), a.getBio())).toList(),
                b.getCategories().stream().sorted(Comparator.comparing(Category::getName)).map(this::toCatDto).toList(),
                total, avail
        );
    }

    public CategoryDto toCatDto(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getAccentColor(), c.getIconName());
    }
}
