package com.bookverse.library.service;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.entity.Member;
import com.bookverse.library.exception.BookVerseException;
import com.bookverse.library.repository.MemberRepository;
import com.bookverse.library.security.BookVersePrincipal;
import com.bookverse.library.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final MemberRepository memberRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(MemberRepository memberRepo, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwtService) {
        this.memberRepo = memberRepo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password()));
        BookVersePrincipal principal = (BookVersePrincipal) auth.getPrincipal();
        Member m = memberRepo.findById(principal.getId())
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found"));
        return new AuthResponse(jwtService.generateToken(principal), toDto(m));
    }

    @Transactional
    public MemberDto register(RegisterRequest req) {
        if (memberRepo.existsByEmailIgnoreCase(req.email())) {
            throw new BookVerseException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        if (memberRepo.existsByMemberCodeIgnoreCase(req.memberCode())) {
            throw new BookVerseException(HttpStatus.CONFLICT, "This member code is already registered.");
        }
        Member m = new Member();
        m.setMemberCode(req.memberCode().trim().toUpperCase());
        m.setFullName(req.fullName().trim());
        m.setEmail(req.email().trim().toLowerCase());
        m.setPasswordHash(encoder.encode(req.password()));
        m.setDepartment(req.department().trim());
        // Self-registration is limited to STUDENT or FACULTY
        m.setRole(req.role() == com.bookverse.library.enums.Role.FACULTY
                ? com.bookverse.library.enums.Role.FACULTY
                : com.bookverse.library.enums.Role.STUDENT);
        m.setAvatarColor("#34265C");
        m.setActive(true);
        return toDto(memberRepo.save(m));
    }

    public MemberDto getProfile(Long memberId) {
        return memberRepo.findById(memberId).map(AuthService::toDto)
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found"));
    }

    @Transactional
    public void changePassword(Long memberId, PasswordChangeRequest req) {
        Member m = memberRepo.findById(memberId)
                .orElseThrow(() -> new BookVerseException(HttpStatus.NOT_FOUND, "Member not found"));
        if (!encoder.matches(req.currentPassword(), m.getPasswordHash())) {
            throw new BookVerseException(HttpStatus.BAD_REQUEST, "Current password does not match.");
        }
        m.setPasswordHash(encoder.encode(req.newPassword()));
        memberRepo.save(m);
    }

    public static MemberDto toDto(Member m) {
        return new MemberDto(m.getId(), m.getMemberCode(), m.getFullName(), m.getEmail(),
                m.getRole(), m.getDepartment(), m.getAvatarColor(), m.isActive(), m.getCreatedAt());
    }
}
