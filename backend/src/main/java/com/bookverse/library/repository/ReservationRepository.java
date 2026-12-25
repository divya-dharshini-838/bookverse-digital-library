package com.bookverse.library.repository;

import com.bookverse.library.entity.Reservation;
import com.bookverse.library.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByMemberIdOrderByReservedAtDesc(Long memberId);
    List<Reservation> findByStatusInOrderByReservedAtAsc(Collection<ReservationStatus> statuses);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservedAtAsc(Long bookId, ReservationStatus status);
    Optional<Reservation> findFirstByMemberIdAndBookIdAndStatusOrderByReservedAtAsc(Long memberId, Long bookId, ReservationStatus status);
    boolean existsByMemberIdAndBookIdAndStatusIn(Long memberId, Long bookId, Collection<ReservationStatus> statuses);
    boolean existsByBookIdAndStatusIn(Long bookId, Collection<ReservationStatus> statuses);
    long countByStatusIn(Collection<ReservationStatus> statuses);
    long countByBookIdAndStatusIn(Long bookId, Collection<ReservationStatus> statuses);
}
