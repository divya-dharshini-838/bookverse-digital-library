package com.bookverse.library.repository;

import com.bookverse.library.entity.LoanPolicy;
import com.bookverse.library.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanPolicyRepository extends JpaRepository<LoanPolicy, Role> {}
