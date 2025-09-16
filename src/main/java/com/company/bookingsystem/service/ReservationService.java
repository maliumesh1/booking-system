package com.company.bookingsystem.service;

import com.company.bookingsystem.dto.ReservationDto;
import com.company.bookingsystem.entity.Reservation;

import com.company.bookingsystem.entity.Resource;
import com.company.bookingsystem.entity.User;
import com.company.bookingsystem.enums.ReservationStatus;
import com.company.bookingsystem.enums.Role;
import com.company.bookingsystem.exception.AccessDeniedException;
import com.company.bookingsystem.exception.ReservationConflictException;
import com.company.bookingsystem.exception.ResourceNotFoundException;
import com.company.bookingsystem.repository.ReservationRepository;
import com.company.bookingsystem.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceService resourceService;
    private final UserService userService;

    public Page<Reservation> getReservations(ReservationStatus status, BigDecimal minPrice,
                                             BigDecimal maxPrice, Pageable pageable) {
        UserPrincipal currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return reservationRepository.findWithFilters(status, minPrice, maxPrice, pageable);
        } else {
            return reservationRepository.findByUserIdWithFilters(
                    currentUser.getId(), status, minPrice, maxPrice, pageable);
        }
    }

    public Reservation getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        UserPrincipal currentUser = getCurrentUser();
        if (currentUser.getRole() == Role.USER && !reservation.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only access your own reservations");
        }

        return reservation;
    }

    public Reservation createReservation(ReservationDto reservationDto) {
        UserPrincipal currentUser = getCurrentUser();

        // For regular users, use their ID from JWT
        if (currentUser.getRole() == Role.USER) {
            reservationDto.setUserId(currentUser.getId());
        }

        Resource resource = resourceService.getResourceById(reservationDto.getResourceId());
        User user = userService.findByUsername(
                currentUser.getRole() == Role.ADMIN && reservationDto.getUserId() != null ?
                        getUsernameById(reservationDto.getUserId()) : currentUser.getUsername()
        );

        // Check for overlapping reservations
        if (reservationRepository.existsOverlappingConfirmedReservation(
                resource.getId(), reservationDto.getStartTime(), reservationDto.getEndTime())) {
            throw new ReservationConflictException("Resource is already booked for the selected time period");
        }

        Reservation reservation = Reservation.builder()
                .resource(resource)
                .user(user)
                .status(reservationDto.getStatus())
                .price(reservationDto.getPrice())
                .startTime(reservationDto.getStartTime())
                .endTime(reservationDto.getEndTime())
                .build();

        return reservationRepository.save(reservation);
    }

    public Reservation updateReservation(Long id, ReservationDto reservationDto) {
        Reservation reservation = getReservationById(id); // This also checks access permissions

        if (reservationDto.getResourceId() != null) {
            Resource resource = resourceService.getResourceById(reservationDto.getResourceId());
            reservation.setResource(resource);
        }

        if (reservationDto.getStatus() != null) {
            reservation.setStatus(reservationDto.getStatus());
        }

        if (reservationDto.getPrice() != null) {
            reservation.setPrice(reservationDto.getPrice());
        }

        if (reservationDto.getStartTime() != null) {
            reservation.setStartTime(reservationDto.getStartTime());
        }

        if (reservationDto.getEndTime() != null) {
            reservation.setEndTime(reservationDto.getEndTime());
        }

        return reservationRepository.save(reservation);
    }

    public void deleteReservation(Long id) {
        Reservation reservation = getReservationById(id); // This also checks access permissions
        reservationRepository.delete(reservation);
    }

    private UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (UserPrincipal) authentication.getPrincipal();
    }

    // This is a simplified method - in real implementation, you'd need a proper user lookup
    private String getUsernameById(Long userId) {
        // Implementation depends on your needs
        return "admin"; // Placeholder
    }
}