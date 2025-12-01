package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Booking;
import com.SportsSpherePortal.Service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/book/{userId}/{facilityId}/{slotId}")
    public ResponseEntity<?> bookCourtSlot(
            @PathVariable Long userId,
            @PathVariable Long facilityId,
            @PathVariable Long slotId) {

        Optional<Object> result = bookingService.bookCourtSlot(userId, facilityId, slotId);

        if (result.isPresent() && result.get() instanceof String) {
            return ResponseEntity.badRequest().body(result.get());
        } else if (result.isPresent() && result.get() instanceof Booking) {
            return ResponseEntity.ok(result.get());
        } else {
            return ResponseEntity.internalServerError().body("Unexpected error occurred.");
        }
    }

    @PutMapping("/cancel/{bookingId}/user/{userId}")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long bookingId,
            @PathVariable Long userId) {

        Optional<Object> result = bookingService.cancelBooking(bookingId, userId);

        return ResponseEntity.ok(result.get());
    }

    @GetMapping("/user/{userId}")
    public Optional<Object> getUserBookings(@PathVariable Long userId) {
        return bookingService.getAllBookingsByUser(userId);
    }

    @GetMapping("/facility/{facilityId}")
    public Optional<Object> getBookingsByFacility(@PathVariable Long facilityId) {
        return bookingService.getAllBookingsByFacility(facilityId);
    }

    @GetMapping("/courtSlot/{courtSlotId}")
    public Optional<Object> getBookingsByCourtSlot(@PathVariable Long courtSlotId) {
        return bookingService.getAllBookingsBySlot(courtSlotId);

    }

    @GetMapping("/facility/{facilityId}/user/{userId}")
    public ResponseEntity<List<Booking>> getPaidActiveBookingsByFacilityAndUser(
            @PathVariable Long facilityId,
            @PathVariable Long userId
    ) {
        List<Booking> bookings = bookingService.getPaidActiveBookingsByFacilityAndUser(facilityId, userId);
        return ResponseEntity.ok(bookings);
    }
}
