package com.bookverse.library.controller;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogueController {
    private final LibraryService libraryService;
    public CatalogueController(LibraryService libraryService) { this.libraryService = libraryService; }

    @GetMapping("/books")
    public Page<BookDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @PageableDefault(size = 12, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return libraryService.searchBooks(q, categoryId, department, availableOnly, pageable);
    }

    @GetMapping("/books/{id}")
    public BookDetailDto detail(@PathVariable Long id) { return libraryService.getBookDetail(id); }

    @GetMapping("/departments")
    public List<String> departments() { return libraryService.getDepartments(); }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<BookDetailDto> create(@Valid @RequestBody BookRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.createBook(req));
    }

    @PutMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public BookDetailDto update(@PathVariable Long id, @Valid @RequestBody BookRequest req) { return libraryService.updateBook(id, req); }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) { libraryService.deleteBook(id); return ResponseEntity.noContent().build(); }

    @PostMapping("/books/{id}/copies")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<BookCopyDto> addCopy(@PathVariable Long id, @Valid @RequestBody AddCopyRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.addCopy(id, req));
    }

    @PatchMapping("/copies/{barcode}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public BookCopyDto updateCopy(@PathVariable String barcode, @RequestBody UpdateCopyRequest req) {
        return libraryService.updateCopy(barcode, req);
    }

    @GetMapping("/authors")
    public List<AuthorDto> authors(@RequestParam(required = false) String q) { return libraryService.listAuthors(q); }

    @PostMapping("/authors")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<AuthorDto> createAuthor(@Valid @RequestBody AuthorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.saveAuthor(null, req));
    }

    @PutMapping("/authors/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public AuthorDto updateAuthor(@PathVariable Long id, @Valid @RequestBody AuthorRequest req) { return libraryService.saveAuthor(id, req); }

    @DeleteMapping("/authors/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) { libraryService.deleteAuthor(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/categories")
    public List<CategoryDto> categories() { return libraryService.listCategories(); }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.saveCategory(null, req));
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) { return libraryService.saveCategory(id, req); }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) { libraryService.deleteCategory(id); return ResponseEntity.noContent().build(); }
}
