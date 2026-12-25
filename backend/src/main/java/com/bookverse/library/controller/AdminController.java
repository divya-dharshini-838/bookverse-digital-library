package com.bookverse.library.controller;

import com.bookverse.library.dto.LibraryDtos.*;
import com.bookverse.library.enums.Role;
import com.bookverse.library.service.MemberService;
import com.bookverse.library.service.StatsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final MemberService memberService;
    private final StatsService statsService;

    public AdminController(MemberService memberService, StatsService statsService) {
        this.memberService = memberService;
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public AdminStatsDto stats() { return statsService.getStats(); }

    @GetMapping("/members")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public Page<MemberDto> members(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 30) Pageable pageable) {
        return memberService.search(q, role, active, pageable);
    }

    @PostMapping("/members")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MemberDto> create(@Valid @RequestBody CreateMemberRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(req));
    }

    @PatchMapping("/members/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    public MemberDto toggle(@PathVariable Long id, @RequestBody ToggleStatusRequest req) {
        return memberService.toggleStatus(id, req.active());
    }

    @GetMapping("/policies")
    public List<LoanPolicyDto> policies() { return memberService.policies(); }

    @PutMapping("/policies/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanPolicyDto updatePolicy(@PathVariable Role role, @Valid @RequestBody UpdatePolicyRequest req) {
        return memberService.updatePolicy(role, req);
    }
}
