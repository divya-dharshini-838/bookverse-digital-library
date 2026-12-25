package com.bookverse.library.service;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.enums.*;
import com.bookverse.library.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
public class StatsService {
    private final BookRepository bookRepo;
    private final BookCopyRepository copyRepo;
    private final MemberRepository memberRepo;
    private final LoanRepository loanRepo;
    private final ReservationRepository resRepo;
    private final FineRepository fineRepo;
    private final CategoryRepository categoryRepo;
    private final LibraryService libraryService;

    public StatsService(BookRepository bookRepo, BookCopyRepository copyRepo, MemberRepository memberRepo,
                        LoanRepository loanRepo, ReservationRepository resRepo, FineRepository fineRepo,
                        CategoryRepository categoryRepo, LibraryService libraryService) {
        this.bookRepo = bookRepo;
        this.copyRepo = copyRepo;
        this.memberRepo = memberRepo;
        this.loanRepo = loanRepo;
        this.resRepo = resRepo;
        this.fineRepo = fineRepo;
        this.categoryRepo = categoryRepo;
        this.libraryService = libraryService;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getStats() {
        Map<String, Long> byCat = new LinkedHashMap<>();
        categoryRepo.findAllByOrderByNameAsc().forEach(c -> byCat.put(c.getName(), 0L));
        Map<String, Long> byDept = new LinkedHashMap<>();
        bookRepo.findAll().forEach(b -> {
            b.getCategories().forEach(c -> byCat.merge(c.getName(), 1L, Long::sum));
            byDept.merge(b.getDepartment(), 1L, Long::sum);
        });

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (CopyStatus s : CopyStatus.values()) byStatus.put(s.name(), copyRepo.countByStatus(s));

        List<TopBookDto> top = loanRepo.findTopBorrowed(PageRequest.of(0, 6)).stream()
                .map(r -> new TopBookDto((Long) r[0], (String) r[1], (String) r[2], (String) r[3], (Long) r[4]))
                .toList();

        List<BookDto> recent = bookRepo.findTop6ByOrderByCreatedAtDescIdDesc().stream()
                .map(libraryService::toBookDto).toList();

        return new AdminStatsDto(
                bookRepo.count(), copyRepo.count(),
                copyRepo.countByStatus(CopyStatus.AVAILABLE), copyRepo.countByStatus(CopyStatus.ON_LOAN),
                memberRepo.count(), loanRepo.countByStatus(LoanStatus.ACTIVE),
                loanRepo.countOverdueLoans(LocalDate.now()),
                resRepo.countByStatusIn(List.of(ReservationStatus.WAITING, ReservationStatus.HELD)),
                fineRepo.sumAllUnpaid(), fineRepo.sumAllCollected(),
                byCat, byStatus, byDept, top, recent
        );
    }
}
