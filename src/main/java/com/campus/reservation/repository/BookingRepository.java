package com.campus.reservation.repository;

import com.campus.reservation.entity.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    // Strict comparisons allow consecutive bookings to touch at their endpoints.
    @Query("""
            select case when count(b) > 0 then true else false end from Booking b
            where b.facility.id = :facilityId and b.bookingDate = :date
              and b.status in :statuses and b.startTime < :end and b.endTime > :start
            """)
    boolean hasOverlap(@Param("facilityId") Long facilityId, @Param("date") LocalDate date,
                       @Param("start") LocalTime start, @Param("end") LocalTime end,
                       @Param("statuses") Collection<BookingStatus> statuses);

    List<Booking> findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
            Long facilityId, LocalDate from, LocalDate through, Collection<BookingStatus> statuses);

    @EntityGraph(attributePaths = "facility")
    List<Booking> findByUserIdOrderByBookingDateDescStartTimeDesc(Long userId);

    @Query("select b.facility.id from Booking b where b.id = :id")
    Optional<Long> findFacilityId(@Param("id") Long id);

    long countByStatus(BookingStatus status);
    long countByBookingDate(LocalDate date);
}
