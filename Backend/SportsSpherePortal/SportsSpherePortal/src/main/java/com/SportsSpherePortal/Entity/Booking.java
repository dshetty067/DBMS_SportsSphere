package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference(value = "user-bookings")
    private User user;

    @ManyToOne
    @JoinColumn(name = "facility_id", nullable = false)
    @JsonBackReference(value = "facility-bookings")
    private Facility facility;

    @ManyToOne
    @JoinColumn(name = "slot_id", nullable = false)

    private CourtSlot slot;

    private Double amount;

    @Column(name = "payment_status")
    private String paymentStatus; // "pending", "paid", "refunded"

    @Column(name = "booking_status")
    private String bookingStatus; // "requested", "approved", "cancelled", "completed"

    @Column(name = "created_at")
    private Date createdAt = new Date();
}
