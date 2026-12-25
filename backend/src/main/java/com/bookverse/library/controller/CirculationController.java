package com.bookverse.library.controller;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.enums.Role;
import com.bookverse.library.security.BookVersePrincipal;
import com.bookverse.library.service.CirculationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CirculationController {
    private final CirculationService service;
    public CirculationController(CirculationService service) { this.service = service; }

    @PostMapping("/loans")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public ResponseEntity<LoanDto> issue(@Valid @RequestBody IssueRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.issue(req));
    }

    @PostMapping("/loans/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public LoanDto returnLoan(@PathVariable Long id) { return service.returnLoan(id); }

    @PostMapping("/loans/return-barcode")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public LoanDto returnByBarcode(@Valid @RequestBody ReturnBarcodeRequest req) { return service.returnByBarcode(req.barcode()); }

    @PostMapping("/loans/{id}/renew")
    public LoanDto renew(@PathVariable Long id, @AuthenticationPrincipal BookVersePrincipal p) {
        boolean staff = p.getRole() == Role.ADMIN || p.getRole() == Role.LIBRARIAN;
        return service.renew(id, p.getId(), staff);
    }

    @PostMapping("/loans/{id}/lost")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public LoanDto markLost(@PathVariable Long id) { return service.markLost(id); }

    @GetMapping("/loans/active")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public Page<LoanDto> active(@PageableDefault(size = 30) Pageable pageable) { return service.activeLoans(pageable); }

    @GetMapping("/loans/overdue")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public Page<LoanDto> overdue(@PageableDefault(size = 30) Pageable pageable) { return service.overdueLoans(pageable); }

    @GetMapping("/loans/all")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public Page<LoanDto> all(@PageableDefault(size = 30) Pageable pageable) { return service.allLoans(pageable); }

    @GetMapping("/me/loans")
    public List<LoanDto> myLoans(@AuthenticationPrincipal BookVersePrincipal p) { return service.myLoans(p.getId()); }

    @PostMapping("/books/{id}/reserve")
    public ResponseEntity<ReservationDto> reserve(@PathVariable Long id, @AuthenticationPrincipal BookVersePrincipal p) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.reserve(p.getId(), id));
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, @AuthenticationPrincipal BookVersePrincipal p) {
        boolean staff = p.getRole() == Role.ADMIN || p.getRole() == Role.LIBRARIAN;
        service.cancelReservation(id, p.getId(), staff);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/reservations")
    public List<ReservationDto> myReservations(@AuthenticationPrincipal BookVersePrincipal p) { return service.myReservations(p.getId()); }

    @GetMapping("/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public List<ReservationDto> queue() { return service.queue(); }

    @GetMapping("/me/fines")
    public List<FineDto> myFines(@AuthenticationPrincipal BookVersePrincipal p) { return service.myFines(p.getId()); }

    @GetMapping("/fines")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public List<FineDto> allFines() { return service.allFines(); }

    @GetMapping("/fines/unpaid")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public List<FineDto> unpaidFines() { return service.unpaidFines(); }

    @PostMapping("/fines/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public FineDto pay(@PathVariable Long id, @Valid @RequestBody PayFineRequest req) { return service.payFine(id, req.receiptNo()); }
}
