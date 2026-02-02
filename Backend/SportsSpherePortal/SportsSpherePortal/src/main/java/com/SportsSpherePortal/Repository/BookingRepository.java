package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.Booking;
import com.SportsSpherePortal.Entity.Event;
import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByFacilityId(Long facilityId);
    List<Booking> findBySlotId(Long slotId);
    @Query("SELECT b FROM Booking b WHERE b.facility.id = :facilityId " +
            "AND b.user.id = :userId " +
            "AND b.paymentStatus = 'paid' " +
            "AND (b.slot.date > CURRENT_DATE OR " +
            "     (b.slot.date = CURRENT_DATE AND FUNCTION('STR_TO_DATE', b.slot.endTime, '%H:%i') > FUNCTION('STR_TO_DATE', :currentTime, '%H:%i')))")
    List<Booking> findPaidActiveBookingsByFacilityAndUser(
            @Param("facilityId") Long facilityId,
            @Param("userId") Long userId,
            @Param("currentTime") String currentTime
    );

    List<Booking> findByFacilityIdAndUserIdOrderByCreatedAtDesc(Long facilityId, Long studentId);

    @Query("""
        SELECT COUNT(b)
        FROM Booking b
        WHERE b.facility.id = :facilityId
        AND b.bookingStatus = 'approved'
        AND b.createdAt BETWEEN :startDate AND :endDate
    """)
    Long countBookings(Long facilityId, Date startDate, Date endDate);

    @Query("""
        SELECT COALESCE(SUM(b.amount), 0)
        FROM Booking b
        WHERE b.facility.id = :facilityId
        AND b.bookingStatus = 'approved'
        AND b.createdAt BETWEEN :startDate AND :endDate
    """)
    Double sumRevenue(Long facilityId, Date startDate, Date endDate);
}
