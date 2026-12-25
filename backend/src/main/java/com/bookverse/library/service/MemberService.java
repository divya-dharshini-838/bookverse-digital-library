package com.bookverse.library.service;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.entity.LoanPolicy;
import com.bookverse.library.entity.Member;
import com.bookverse.library.enums.Role;
import com.bookverse.library.exception.BookVerseException;
import com.bookverse.library.repository.LoanPolicyRepository;
import com.bookverse.library.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MemberService {
    private final MemberRepository memberRepo;
    private final LoanPolicyRepository policyRepo;
    private final PasswordEncoder encoder;

    public MemberService(MemberRepository memberRepo, LoanPolicyRepository policyRepo, PasswordEncoder encoder) {
        this.memberRepo = memberRepo;
        this.policyRepo = policyRepo;
        this.encoder = encoder;
    }

    public Page<MemberDto> search(String q, Role role, Boolean active, Pageable pageable) {
        return memberRepo.search(q, role, active, pageable).map(AuthService::toDto);
    }

    @Transactional
    public MemberDto create(CreateMemberRequest req) {
        if (memberRepo.existsByEmailIgnoreCase(req.email())) {
            throw new BookVerseException(HttpStatus.CONFLICT, "Email already registered.");
        }
        if (memberRepo.existsByMemberCodeIgnoreCase(req.memberCode())) {
            throw new BookVerseException(HttpStatus.CONFLICT, "Member code already registered.");
        }
        Member m = new Member();
        m.setMemberCode(req.memberCode().trim().toUpperCase());
        m.setFullName(req.fullName().trim());
        m.setEmail(req.email().trim().toLowerCase());
        m.setPasswordHash(encoder.encode(req.password()));
        m.setDepartment(req.department().trim());
        m.setRole(req.role());
        m.setAvatarColor("#34265C");
        m.setActive(true);
        return AuthService.toDto(memberRepo.save(m));
    }

    @Transactional
    public MemberDto toggleStatus(Long id, boolean active) {
        Member m = memberRepo.findById(id).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found."));
        m.setActive(active);
        return AuthService.toDto(memberRepo.save(m));
    }

    public List<LoanPolicyDto> policies() {
        return policyRepo.findAll().stream()
                .map(p -> new LoanPolicyDto(p.getMemberRole(), p.getLoanDays(), p.getMaxBooks(), p.getFinePerDay(), p.getMaxRenewals()))
                .toList();
    }

    @Transactional
    public LoanPolicyDto updatePolicy(Role role, UpdatePolicyRequest req) {
        LoanPolicy p = policyRepo.findById(role).orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Policy not found."));
        p.setLoanDays(req.loanDays());
        p.setMaxBooks(req.maxBooks());
        p.setFinePerDay(req.finePerDay());
        p.setMaxRenewals(req.maxRenewals());
        LoanPolicy s = policyRepo.save(p);
        return new LoanPolicyDto(s.getMemberRole(), s.getLoanDays(), s.getMaxBooks(), s.getFinePerDay(), s.getMaxRenewals());
    }
}
