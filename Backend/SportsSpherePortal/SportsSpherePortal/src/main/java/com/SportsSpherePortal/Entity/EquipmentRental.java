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
@Table(name = "equipment_rentals")
public class EquipmentRental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference(value = "user-rentals")
    private User user;

    @ManyToOne
    @JoinColumn(name = "equipment_id", nullable = false)
    @JsonBackReference(value = "equipment-rentals")
    private Equipment equipment;

    private int quantity;

    @Column(name = "rent_amount")
    private Double rentAmount;

    @Column(name = "payment_status")
    private String paymentStatus; // "pending" or "paid"

    @Column(name = "rental_status")
    private String rentalStatus; // "requested", "approved", "returned", "cancelled"

    @Column(name = "rented_at")
    private Date rentedAt = new Date();

    @Column(name = "returned_at")
    private Date returnedAt;
}