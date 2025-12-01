package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final UserRepository userRepository;
    private final FacilityRepository facilityRepository;
    private final CourtSlotRepository courtSlotRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public Optional<Object> bookCourtSlot(Long userId, Long facilityId, Long slotId) {
        // --- 1. Fetch user ---
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.of("User not found");
        }
        User user = userOpt.get();

        // --- 2. Fetch facility ---
        Optional<Facility> facilityOpt = facilityRepository.findById(facilityId);
        if (facilityOpt.isEmpty()) {
            return Optional.of("Facility not found");
        }
        Facility facility = facilityOpt.get();

        // --- 3. Fetch slot ---
        Optional<CourtSlot> slotOpt = courtSlotRepository.findById(slotId);
        if (slotOpt.isEmpty()) {
            return Optional.of("Court slot not found");
        }
        CourtSlot slot = slotOpt.get();

        // --- 4. Validate slot availability ---
        if (!"available".equalsIgnoreCase(slot.getStatus())) {
            return Optional.of("This slot is already booked or unavailable.");
        }

        // --- 5. Check wallet balance ---
        double slotAmount = slot.getAmount();
        if (user.getWalletBalance() < slotAmount) {
            return Optional.of("Insufficient balance. Please recharge your wallet.");
        }

        // --- 6. Deduct amount & mark slot as booked ---
        user.setWalletBalance(user.getWalletBalance() - slotAmount);
        slot.setStatus("booked");
        courtSlotRepository.save(slot);
        userRepository.save(user);

        // --- 7. Create and save booking ---
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFacility(facility);
        booking.setSlot(slot);
        booking.setAmount(slotAmount);
        booking.setPaymentStatus("paid");
        booking.setBookingStatus("approved");
        booking.setCreatedAt(new Date());

        bookingRepository.save(booking);

        return Optional.of(booking);
    }

    // Cancel a booking
    @Transactional
    public Optional<Object> cancelBooking(Long bookingId, Long userId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) return Optional.of("Booking not found");

        Booking booking = bookingOpt.get();

        // Check if the booking belongs to the user
        if (!booking.getUser().getId().equals(userId)) {
            return Optional.of("You are not authorized to cancel this booking.");
        }

        // Refund the user
        User user = booking.getUser();
        user.setWalletBalance(user.getWalletBalance() + booking.getAmount());
        userRepository.save(user);

        // Free the slot
        CourtSlot slot = booking.getSlot();
        slot.setStatus("available");
        courtSlotRepository.save(slot);

        // ❗ Delete booking instead of updating status
        bookingRepository.delete(booking);

        return Optional.of("Booking cancelled and removed. Amount refunded to wallet.");
    }


    @Transactional
    public Optional<Object> getAllBookingsByUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.of("User not found");
        }

        // Fetch all bookings made by this user
        return Optional.of(bookingRepository.findByUserId(userId));
    }

    // ------------------- GET BOOKINGS BY FACILITY -------------------
    @Transactional
    public Optional<Object> getAllBookingsByFacility(Long facilityId) {
        Optional<Facility> facilityOpt = facilityRepository.findById(facilityId);
        if (facilityOpt.isEmpty()) {
            return Optional.of("Facility not found");
        }

        List<Booking> bookings = bookingRepository.findByFacilityId(facilityId);
        if (bookings.isEmpty()) {
            return Optional.of("No bookings found for this facility.");
        }

        return Optional.of(bookings);
    }

    // ------------------- GET BOOKINGS BY COURT SLOT -------------------
    @Transactional
    public Optional<Object> getAllBookingsBySlot(Long slotId) {
        Optional<CourtSlot> slotOpt = courtSlotRepository.findById(slotId);
        if (slotOpt.isEmpty()) {
            return Optional.of("Court slot not found");
        }

        List<Booking> bookings = bookingRepository.findBySlotId(slotId);
        if (bookings.isEmpty()) {
            return Optional.of("No bookings found for this court slot.");
        }

        return Optional.of(bookings);
    }

    //GET BOOKINGS BY FACILITY ID AND USER ID AND WHICH ARE ACTIVE
    public List<Booking> getPaidActiveBookingsByFacilityAndUser(Long facilityId, Long userId) {
        String currentTime = new SimpleDateFormat("HH:mm").format(new Date());
        return bookingRepository.findPaidActiveBookingsByFacilityAndUser(facilityId, userId, currentTime);
    }
}
