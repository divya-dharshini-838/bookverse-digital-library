package com.bookverse.library.config;

import com.bookverse.library.entity.*;
import com.bookverse.library.enums.*;
import com.bookverse.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("!test")
public class SeedDataRunner implements CommandLineRunner {
    private final MemberRepository memberRepo;
    private final BookCopyRepository copyRepo;
    private final BookRepository bookRepo;
    private final LoanRepository loanRepo;
    private final FineRepository fineRepo;
    private final ReservationRepository resRepo;
    private final PasswordEncoder encoder;

    public SeedDataRunner(MemberRepository memberRepo, BookCopyRepository copyRepo, BookRepository bookRepo,
                          LoanRepository loanRepo, FineRepository fineRepo, ReservationRepository resRepo,
                          PasswordEncoder encoder) {
        this.memberRepo = memberRepo;
        this.copyRepo = copyRepo;
        this.bookRepo = bookRepo;
        this.loanRepo = loanRepo;
        this.fineRepo = fineRepo;
        this.resRepo = resRepo;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (memberRepo.count() > 0) return;

        saveMember("BV-ADM-01", "Clara Sterling", "admin@bookverse.edu", "Admin@123", Role.ADMIN, "Library Leadership", "#34265C", true);
        saveMember("BV-LIB-01", "Oliver Bennett", "librarian@bookverse.edu", "Librarian@123", Role.LIBRARIAN, "Central Library", "#FF9874", true);
        Member student = saveMember("BV-STU-101", "Maya Patel", "student@bookverse.edu", "Student@123", Role.STUDENT, "Computer Science", "#4A6FA5", true);
        Member student2 = saveMember("BV-STU-102", "Noah Kim", "noah@bookverse.edu", "Student@123", Role.STUDENT, "Design", "#2D6A4F", true);
        Member faculty = saveMember("BV-FAC-201", "Dr. Elena Brooks", "faculty@bookverse.edu", "Faculty@123", Role.FACULTY, "Computer Science", "#7C4D8C", true);
        saveMember("BV-STU-103", "Zara Khan", "zara@bookverse.edu", "Student@123", Role.STUDENT, "Physics", "#B56576", false);

        LocalDate today = LocalDate.now();
        seedLoan(student, "BV-1001", today.minusDays(4), today.plusDays(10), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student, "BV-1003", today.minusDays(18), today.minusDays(4), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student2, "BV-1005", today.minusDays(20), today.minusDays(6), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(faculty, "BV-1009", today.minusDays(6), today.plusDays(24), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student, "BV-1007", today.minusDays(22), today.minusDays(8), today.minusDays(5), LoanStatus.RETURNED, CopyStatus.AVAILABLE, new BigDecimal("6.00"));
        seedLoan(faculty, "BV-1013", today.minusDays(5), today.plusDays(25), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);

        // Book 7 (Project Hail Mary) has 1 copy (BV-1013, on loan), so seed a waiting reservation for student
        bookRepo.findById(7L).ifPresent(book -> {
            Reservation r = new Reservation();
            r.setMember(student);
            r.setBook(book);
            r.setStatus(ReservationStatus.WAITING);
            resRepo.save(r);
        });
    }

    private Member saveMember(String code, String name, String email, String pass, Role role, String dept, String color, boolean active) {
        Member m = new Member();
        m.setMemberCode(code);
        m.setFullName(name);
        m.setEmail(email);
        m.setPasswordHash(encoder.encode(pass));
        m.setRole(role);
        m.setDepartment(dept);
        m.setAvatarColor(color);
        m.setActive(active);
        return memberRepo.save(m);
    }

    private void seedLoan(Member m, String barcode, LocalDate issued, LocalDate due, LocalDate returned,
                          LoanStatus status, CopyStatus copyStatus, BigDecimal fineAmt) {
        copyRepo.findByBarcodeIgnoreCase(barcode).ifPresent(c -> {
            c.setStatus(copyStatus);
            copyRepo.save(c);
            Loan l = new Loan();
            l.setMember(m);
            l.setCopy(c);
            l.setIssuedOn(issued);
            l.setDueOn(due);
            l.setReturnedOn(returned);
            l.setStatus(status);
            Loan saved = loanRepo.save(l);
            if (fineAmt != null) {
                Fine f = new Fine();
                f.setLoan(saved);
                f.setAmount(fineAmt);
                f.setReason("Returned 3 days overdue");
                f.setPaid(false);
                fineRepo.save(f);
            }
        });
    }
}
