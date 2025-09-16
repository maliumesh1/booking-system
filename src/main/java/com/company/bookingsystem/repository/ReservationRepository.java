package com.company.bookingsystem.repository;


import com.company.bookingsystem.entity.Reservation;
import com.company.bookingsystem.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:minPrice IS NULL OR r.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR r.price <= :maxPrice)")
    Page<Reservation> findWithFilters(@Param("status") ReservationStatus status,
                                      @Param("minPrice") BigDecimal minPrice,
                                      @Param("maxPrice") BigDecimal maxPrice,
                                      Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:minPrice IS NULL OR r.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR r.price <= :maxPrice)")
    Page<Reservation> findByUserIdWithFilters(@Param("userId") Long userId,
                                              @Param("status") ReservationStatus status,
                                              @Param("minPrice") BigDecimal minPrice,
                                              @Param("maxPrice") BigDecimal maxPrice,
                                              Pageable pageable);

    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.resource.id = :resourceId AND " +
            "r.status = 'CONFIRMED' AND " +
            "(r.startTime < :endTime AND r.endTime > :startTime)")
    boolean existsOverlappingConfirmedReservation(@Param("resourceId") Long resourceId,
                                                  @Param("startTime") Instant startTime,
                                                  @Param("endTime") Instant endTime);
}