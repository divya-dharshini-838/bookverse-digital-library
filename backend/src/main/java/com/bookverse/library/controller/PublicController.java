package com.bookverse.library.controller;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.service.LibraryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final LibraryService libraryService;
    public PublicController(LibraryService libraryService) { this.libraryService = libraryService; }

    @GetMapping("/landing")
    public LandingDataDto landing() { return libraryService.getLandingData(); }

    @GetMapping("/books")
    public Page<BookDto> browse(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @PageableDefault(size = 12, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return libraryService.searchBooks(q, categoryId, department, availableOnly, pageable);
    }

    @GetMapping("/books/{id}")
    public BookDetailDto detail(@PathVariable Long id) { return libraryService.getBookDetail(id); }

    @GetMapping("/categories")
    public List<CategoryDto> categories() { return libraryService.listCategories(); }

    @GetMapping("/departments")
    public List<String> departments() { return libraryService.getDepartments(); }
}
