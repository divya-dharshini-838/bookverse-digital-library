package com.bookverse.library.service;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.entity.*;
import com.bookverse.library.enums.*;
import com.bookverse.library.exception.BookVerseException;
import com.bookverse.library.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CirculationService {
    private final LoanRepository loanRepo;
    private final BookCopyRepository copyRepo;
    private final BookRepository bookRepo;
    private final MemberRepository memberRepo;
    private final LoanPolicyRepository policyRepo;
    private final FineRepository fineRepo;
    private final ReservationRepository resRepo;
    private final FineCalculatorService fineCalc;
    private final BigDecimal lostFee;
    private final int holdDays;
    private final BigDecimal maxUnpaid;

    public CirculationService(LoanRepository loanRepo, BookCopyRepository copyRepo, BookRepository bookRepo,
                              MemberRepository memberRepo, LoanPolicyRepository policyRepo, FineRepository fineRepo,
                              ReservationRepository resRepo, FineCalculatorService fineCalc,
                              @Value("${bookverse.library.lost-fee:450.00}") BigDecimal lostFee,
                              @Value("${bookverse.library.hold-days:3}") int holdDays,
                              @Value("${bookverse.library.max-unpaid-fines:100.00}") BigDecimal maxUnpaid) {
        this.loanRepo = loanRepo;
        this.copyRepo = copyRepo;
        this.bookRepo = bookRepo;
        this.memberRepo = memberRepo;
        this.policyRepo = policyRepo;
        this.fineRepo = fineRepo;
        this.resRepo = resRepo;
        this.fineCalc = fineCalc;
        this.lostFee = lostFee;
        this.holdDays = holdDays;
        this.maxUnpaid = maxUnpaid;
    }

    @Transactional
    public LoanDto issue(IssueRequest req) {
        Member m = memberRepo.findByMemberCodeIgnoreCase(req.memberCode().trim())
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found: " + req.memberCode()));
        if (!m.isActive()) throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Member account is inactive.");

        BookCopy c = copyRepo.findByBarcodeIgnoreCase(req.barcode().trim())
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Copy barcode not found: " + req.barcode()));
        LoanPolicy policy = policyRepo.findById(m.getRole())
                .orElseThrow(() -> new BookVerseException(HttpStatus.INTERNAL_SERVER_ERROR, "Loan policy missing."));

        long active = loanRepo.countByMemberIdAndStatus(m.getId(), LoanStatus.ACTIVE);
        if (active >= policy.getMaxBooks()) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Borrow limit of " + policy.getMaxBooks() + " reached.");
        }
        if (fineRepo.sumUnpaidByMember(m.getId()).compareTo(maxUnpaid) > 0) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Member has unpaid fines over Rs " + maxUnpaid);
        }

        if (c.getStatus() == CopyStatus.RESERVED) {
            Optional<Reservation> held = resRepo.findFirstByMemberIdAndBookIdAndStatusOrderByReservedAtAsc(
                    m.getId(), c.getBook().getId(), ReservationStatus.HELD);
            if (held.isEmpty()) throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "This copy is held for another reader.");
            held.get().setStatus(ReservationStatus.FULFILLED);
            resRepo.save(held.get());
        } else if (c.getStatus() != CopyStatus.AVAILABLE) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Copy is not available (" + c.getStatus() + ").");
        }

        LocalDate today = LocalDate.now();
        c.setStatus(CopyStatus.ON_LOAN);
        copyRepo.save(c);

        Loan l = new Loan();
        l.setMember(m);
        l.setCopy(c);
        l.setIssuedOn(today);
        l.setDueOn(today.plusDays(policy.getLoanDays()));
        l.setStatus(LoanStatus.ACTIVE);
        return toLoanDto(loanRepo.save(l));
    }

    @Transactional
    public LoanDto returnLoan(Long loanId) {
        return processReturn(loanRepo.findById(loanId)
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Loan not found.")));
    }

    @Transactional
    public LoanDto returnByBarcode(String barcode) {
        Loan l = loanRepo.findByCopyBarcodeIgnoreCaseAndStatus(barcode.trim(), LoanStatus.ACTIVE)
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "No active loan for barcode: " + barcode));
        return processReturn(l);
    }

    private LoanDto processReturn(Loan l) {
        if (l.getStatus() != LoanStatus.ACTIVE) throw new BookVerseException(HttpStatus.CONFLICT, "Loan already closed.");
        LocalDate today = LocalDate.now();
        l.setReturnedOn(today);
        l.setStatus(LoanStatus.RETURNED);

        LoanPolicy p = policyRepo.findById(l.getMember().getRole()).orElse(null);
        BigDecimal rate = p != null ? p.getFinePerDay() : new BigDecimal("2.00");
        BigDecimal fineAmt = fineCalc.calculateFine(l.getDueOn(), today, rate);
        if (fineAmt.compareTo(BigDecimal.ZERO) > 0) {
            long days = fineCalc.daysOverdue(l.getDueOn(), today);
            Fine f = new Fine();
            f.setLoan(l);
            f.setAmount(fineAmt);
            f.setReason("Returned " + days + " day" + (days == 1 ? "" : "s") + " overdue");
            f.setPaid(false);
            fineRepo.save(f);
            l.setFine(f);
        }

        BookCopy c = l.getCopy();
        Optional<Reservation> next = resRepo.findFirstByBookIdAndStatusOrderByReservedAtAsc(c.getBook().getId(), ReservationStatus.WAITING);
        if (next.isPresent()) {
            Reservation r = next.get();
            r.setStatus(ReservationStatus.HELD);
            r.setHoldUntil(today.plusDays(holdDays));
            resRepo.save(r);
            c.setStatus(CopyStatus.RESERVED);
        } else {
            c.setStatus(CopyStatus.AVAILABLE);
        }
        copyRepo.save(c);
        return toLoanDto(loanRepo.save(l));
    }

    @Transactional
    public LoanDto renew(Long loanId, Long requesterId, boolean isStaff) {
        Loan l = loanRepo.findById(loanId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Loan not found."));
        if (!isStaff && !l.getMember().getId().equals(requesterId)) {
            throw new BookVerseException(HttpStatus.FORBIDDEN, "You can only renew your own loans.");
        }
        if (l.getStatus() != LoanStatus.ACTIVE) throw new BookVerseException(HttpStatus.CONFLICT, "Only active loans can be renewed.");
        LoanPolicy p = policyRepo.findById(l.getMember().getRole()).orElseThrow();
        if (l.getRenewals() >= p.getMaxRenewals()) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Maximum renewals (" + p.getMaxRenewals() + ") reached.");
        }
        if (resRepo.existsByBookIdAndStatusIn(l.getCopy().getBook().getId(), List.of(ReservationStatus.WAITING, ReservationStatus.HELD))) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Cannot renew: another reader has reserved this book.");
        }
        l.setDueOn(l.getDueOn().plusDays(p.getLoanDays()));
        l.setRenewals(l.getRenewals() + 1);
        return toLoanDto(loanRepo.save(l));
    }

    @Transactional
    public LoanDto markLost(Long loanId) {
        Loan l = loanRepo.findById(loanId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Loan not found."));
        if (l.getStatus() != LoanStatus.ACTIVE) throw new BookVerseException(HttpStatus.CONFLICT, "Loan is not active.");
        l.setStatus(LoanStatus.LOST);
        l.setReturnedOn(LocalDate.now());
        BookCopy c = l.getCopy();
        c.setStatus(CopyStatus.LOST);
        c.setItemCondition(ItemCondition.LOST);
        copyRepo.save(c);
        Fine f = new Fine();
        f.setLoan(l);
        f.setAmount(lostFee);
        f.setReason("Lost book replacement fee");
        f.setPaid(false);
        fineRepo.save(f);
        l.setFine(f);
        return toLoanDto(loanRepo.save(l));
    }

    @Transactional(readOnly = true)
    public Page<LoanDto> activeLoans(Pageable pageable) { return loanRepo.findActiveLoans(pageable).map(this::toLoanDto); }

    @Transactional(readOnly = true)
    public Page<LoanDto> overdueLoans(Pageable pageable) { return loanRepo.findOverdueLoans(LocalDate.now(), pageable).map(this::toLoanDto); }

    @Transactional(readOnly = true)
    public Page<LoanDto> allLoans(Pageable pageable) { return loanRepo.findAllByOrderByIssuedOnDescIdDesc(pageable).map(this::toLoanDto); }

    @Transactional(readOnly = true)
    public List<LoanDto> myLoans(Long memberId) { return loanRepo.findByMemberIdOrderByIssuedOnDescIdDesc(memberId).stream().map(this::toLoanDto).toList(); }

    // Reservations
    @Transactional
    public ReservationDto reserve(Long memberId, Long bookId) {
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found."));
        Book b = bookRepo.findById(bookId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Book not found."));
        if (copyRepo.countByBookIdAndStatus(bookId, CopyStatus.AVAILABLE) > 0) {
            throw new BookVerseException(HttpStatus.UNPROCESSABLE_ENTITY, "Copies are available now! Borrow directly from the desk.");
        }
        if (resRepo.existsByMemberIdAndBookIdAndStatusIn(memberId, bookId, List.of(ReservationStatus.WAITING, ReservationStatus.HELD))) {
            throw new BookVerseException(HttpStatus.CONFLICT, "You already reserved this title.");
        }
        Reservation r = new Reservation();
        r.setMember(m);
        r.setBook(b);
        r.setStatus(ReservationStatus.WAITING);
        return toResDto(resRepo.save(r));
    }

    @Transactional
    public void cancelReservation(Long resId, Long memberId, boolean isStaff) {
        Reservation r = resRepo.findById(resId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Reservation not found."));
        if (!isStaff && !r.getMember().getId().equals(memberId)) {
            throw new BookVerseException(HttpStatus.FORBIDDEN, "You can only cancel your own reservations.");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        resRepo.save(r);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> myReservations(Long memberId) { return resRepo.findByMemberIdOrderByReservedAtDesc(memberId).stream().map(this::toResDto).toList(); }

    @Transactional(readOnly = true)
    public List<ReservationDto> queue() { return resRepo.findByStatusInOrderByReservedAtAsc(List.of(ReservationStatus.HELD, ReservationStatus.WAITING)).stream().map(this::toResDto).toList(); }

    // Fines
    @Transactional(readOnly = true)
    public List<FineDto> myFines(Long memberId) { return fineRepo.findByLoanMemberIdOrderByIdDesc(memberId).stream().map(this::toFineDto).toList(); }

    @Transactional(readOnly = true)
    public List<FineDto> allFines() { return fineRepo.findAllByOrderByIdDesc().stream().map(this::toFineDto).toList(); }

    @Transactional(readOnly = true)
    public List<FineDto> unpaidFines() { return fineRepo.findByPaidFalseOrderByIdDesc().stream().map(this::toFineDto).toList(); }

    @Transactional
    public FineDto payFine(Long fineId, String receiptNo) {
        Fine f = fineRepo.findById(fineId).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Fine not found."));
        if (f.isPaid()) throw new BookVerseException(HttpStatus.CONFLICT, "Fine is already paid.");
        f.setPaid(true);
        f.setReceiptNo(receiptNo.trim().toUpperCase());
        f.setPaidAt(Instant.now());
        return toFineDto(fineRepo.save(f));
    }

    private LoanDto toLoanDto(Loan l) {
        LocalDate ref = l.getReturnedOn() != null ? l.getReturnedOn() : LocalDate.now();
        long days = fineCalc.daysOverdue(l.getDueOn(), ref);
        boolean overdue = l.getStatus() == LoanStatus.ACTIVE && LocalDate.now().isAfter(l.getDueOn());
        Book b = l.getCopy().getBook();
        return new LoanDto(
                l.getId(), l.getMember().getId(), l.getMember().getMemberCode(), l.getMember().getFullName(), l.getMember().getRole(),
                b.getId(), b.getTitle(), b.getIsbn(), b.getCoverColor(), b.getCoverAccent(),
                l.getCopy().getId(), l.getCopy().getBarcode(), l.getIssuedOn(), l.getDueOn(), l.getReturnedOn(),
                l.getRenewals(), l.getStatus(), overdue, days, l.getFine() != null ? toFineDto(l.getFine()) : null
        );
    }

    private ReservationDto toResDto(Reservation r) {
        return new ReservationDto(r.getId(), r.getMember().getId(), r.getMember().getMemberCode(), r.getMember().getFullName(),
                r.getBook().getId(), r.getBook().getTitle(), r.getBook().getIsbn(), r.getReservedAt(), r.getStatus(), r.getHoldUntil());
    }

    private FineDto toFineDto(Fine f) {
        Loan l = f.getLoan();
        return new FineDto(f.getId(), l.getId(), l.getCopy().getBook().getTitle(), l.getCopy().getBarcode(),
                l.getMember().getFullName(), l.getMember().getMemberCode(), f.getAmount(), f.getReason(),
                f.isPaid(), f.getReceiptNo(), f.getPaidAt());
    }
}
