package com.bookverse.library.repository;

import com.bookverse.library.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByLoanMemberIdOrderByIdDesc(Long memberId);
    List<Fine> findByPaidFalseOrderByIdDesc();
    List<Fine> findAllByOrderByIdDesc();

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.loan.member.id = :memberId AND f.paid = false")
    BigDecimal sumUnpaidByMember(@Param("memberId") Long memberId);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.paid = false")
    BigDecimal sumAllUnpaid();

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.paid = true")
    BigDecimal sumAllCollected();
}
