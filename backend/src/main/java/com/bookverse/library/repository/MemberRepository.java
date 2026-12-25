package com.bookverse.library.repository;

import com.bookverse.library.entity.Member;
import com.bookverse.library.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmailIgnoreCase(String email);
    Optional<Member> findByMemberCodeIgnoreCase(String memberCode);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByMemberCodeIgnoreCase(String memberCode);
    long countByRole(Role role);
    long countByActiveFalse();

    @Query("""
        SELECT m FROM Member m
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(m.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(m.email) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(m.memberCode) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(m.department) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:role IS NULL OR m.role = :role)
          AND (:active IS NULL OR m.active = :active)
        ORDER BY m.createdAt DESC, m.id DESC
    """)
    Page<Member> search(@Param("q") String q, @Param("role") Role role, @Param("active") Boolean active, Pageable pageable);
}
