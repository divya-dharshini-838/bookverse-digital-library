package com.bookverse.library.dto;

import com.bookverse.library.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class LibraryDtos {

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record RegisterRequest(
            @NotBlank String memberCode,
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String password,
            @NotBlank String department,
            @NotNull Role role
    ) {}

    public record PasswordChangeRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 6) String newPassword) {}

    public record MemberDto(
            Long id, String memberCode, String fullName, String email,
            Role role, String department, String avatarColor, boolean active, Instant createdAt
    ) {}

    public record AuthResponse(String token, MemberDto user) {}

    public record CreateMemberRequest(
            @NotBlank String memberCode,
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String password,
            @NotBlank String department,
            @NotNull Role role
    ) {}

    public record ToggleStatusRequest(boolean active) {}

    public record AuthorDto(Long id, String name, String bio) {}
    public record AuthorRequest(@NotBlank String name, String bio) {}

    public record CategoryDto(Long id, String name, String slug, String description, String accentColor, String iconName) {}
    public record CategoryRequest(@NotBlank String name, String description, String accentColor, String iconName) {}

    public record BookCopyDto(Long id, Long bookId, String barcode, CopyStatus status, ItemCondition itemCondition, LocalDate acquiredOn) {}
    public record AddCopyRequest(@NotBlank String barcode, ItemCondition itemCondition) {}
    public record UpdateCopyRequest(CopyStatus status, ItemCondition itemCondition) {}

    public record BookDto(
            Long id, String isbn, String title, String subtitle, String publisher, Integer publicationYear,
            String department, String language, String shelfCode, String coverColor, String coverAccent,
            String description, boolean featured, Instant createdAt,
            List<AuthorDto> authors, List<CategoryDto> categories,
            long totalCopies, long availableCopies
    ) {}

    public record BookDetailDto(
            Long id, String isbn, String title, String subtitle, String publisher, Integer publicationYear,
            String department, String language, String shelfCode, String coverColor, String coverAccent,
            String description, boolean featured, Instant createdAt,
            List<AuthorDto> authors, List<CategoryDto> categories, List<BookCopyDto> copies,
            long totalCopies, long availableCopies, long waitingReservations
    ) {}

    public record BookRequest(
            @NotBlank String isbn, @NotBlank String title, String subtitle,
            @NotBlank String publisher, @NotNull Integer publicationYear,
            @NotBlank String department, @NotBlank String language, @NotBlank String shelfCode,
            String coverColor, String coverAccent, String description, boolean featured,
            @NotEmpty List<Long> authorIds, @NotEmpty List<Long> categoryIds
    ) {}

    public record IssueRequest(@NotBlank String memberCode, @NotBlank String barcode) {}
    public record ReturnBarcodeRequest(@NotBlank String barcode) {}

    public record FineDto(
            Long id, Long loanId, String bookTitle, String barcode, String memberName, String memberCode,
            BigDecimal amount, String reason, boolean paid, String receiptNo, Instant paidAt
    ) {}

    public record PayFineRequest(@NotBlank String receiptNo) {}

    public record LoanDto(
            Long id, Long memberId, String memberCode, String memberName, Role memberRole,
            Long bookId, String bookTitle, String isbn, String coverColor, String coverAccent,
            Long copyId, String barcode, LocalDate issuedOn, LocalDate dueOn, LocalDate returnedOn,
            int renewals, LoanStatus status, boolean overdue, long daysOverdue, FineDto fine
    ) {}

    public record ReservationDto(
            Long id, Long memberId, String memberCode, String memberName,
            Long bookId, String bookTitle, String isbn, Instant reservedAt,
            ReservationStatus status, LocalDate holdUntil
    ) {}

    public record LoanPolicyDto(Role memberRole, int loanDays, int maxBooks, BigDecimal finePerDay, int maxRenewals) {}
    public record UpdatePolicyRequest(@Min(1) int loanDays, @Min(1) int maxBooks, @DecimalMin("0.0") BigDecimal finePerDay, @Min(0) int maxRenewals) {}

    public record TopBookDto(Long bookId, String title, String isbn, String department, long borrowCount) {}

    public record AdminStatsDto(
            long totalBooks, long totalCopies, long availableCopies, long onLoanCopies,
            long totalMembers, long activeLoans, long overdueLoans, long activeReservations,
            BigDecimal unpaidFines, BigDecimal collectedFines,
            Map<String, Long> booksByCategory, Map<String, Long> copiesByStatus,
            Map<String, Long> booksByDepartment, List<TopBookDto> topBooks, List<BookDto> recentBooks
    ) {}

    public record LandingDataDto(
            long totalBooks, long totalCopies, long totalCategories, long totalMembers,
            List<BookDto> featuredBooks, List<CategoryDto> categories
    ) {}
}
