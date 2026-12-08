package com.campus.reservation.repository;

import com.campus.reservation.entity.Facility;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByActiveTrueOrderByNameAsc();
    List<Facility> findAllByOrderByNameAsc();
    Optional<Facility> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facility f where f.id = :id")
    Optional<Facility> lockById(@Param("id") Long id);
}
