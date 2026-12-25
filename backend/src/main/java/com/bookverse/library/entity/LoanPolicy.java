package com.bookverse.library.entity;

import com.bookverse.library.enums.Role;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "loan_policy")
public class LoanPolicy {
    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", length = 30)
    private Role memberRole;

    @Column(name = "loan_days", nullable = false)
    private int loanDays;

    @Column(name = "max_books", nullable = false)
    private int maxBooks;

    @Column(name = "fine_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal finePerDay;

    @Column(name = "max_renewals", nullable = false)
    private int maxRenewals;

    public LoanPolicy() {}
    public LoanPolicy(Role memberRole, int loanDays, int maxBooks, BigDecimal finePerDay, int maxRenewals) {
        this.memberRole = memberRole;
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.finePerDay = finePerDay;
        this.maxRenewals = maxRenewals;
    }

    public Role getMemberRole() { return memberRole; }
    public void setMemberRole(Role memberRole) { this.memberRole = memberRole; }
    public int getLoanDays() { return loanDays; }
    public void setLoanDays(int loanDays) { this.loanDays = loanDays; }
    public int getMaxBooks() { return maxBooks; }
    public void setMaxBooks(int maxBooks) { this.maxBooks = maxBooks; }
    public BigDecimal getFinePerDay() { return finePerDay; }
    public void setFinePerDay(BigDecimal finePerDay) { this.finePerDay = finePerDay; }
    public int getMaxRenewals() { return maxRenewals; }
    public void setMaxRenewals(int maxRenewals) { this.maxRenewals = maxRenewals; }
}
