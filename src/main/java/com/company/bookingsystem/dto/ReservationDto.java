package com.company.bookingsystem.dto;




import com.company.bookingsystem.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class ReservationDto {
    private Long id;

    @NotNull
    private Long resourceId;

    private Long userId; // Will be set from JWT for regular users

    private ReservationStatus status = ReservationStatus.PENDING;

    @NotNull
    private BigDecimal price;

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;

    private Instant createdAt;
    private Instant updatedAt;

    // For response DTOs
    private String resourceName;
    private String username;
}