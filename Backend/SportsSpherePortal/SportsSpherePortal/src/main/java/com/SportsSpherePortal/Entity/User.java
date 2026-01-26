package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    private String role; // student | admin | coordinator

    private String gender;

    @Column(name = "USN")
    private String usn;

    private String department;

    @Column(name = "academic_year")
    private String academicYear;

    @Column(name = "wallet_balance")
    private Double walletBalance = 0.0;

    @Column(columnDefinition = "JSON")
    private String sportsInterested;

    @Column(columnDefinition = "JSON")
    private String notifications = "[]";

    @Column(name = "created_at")
    private Date createdAt = new Date();

    @Column(name = "updated_at")
    private Date updatedAt = new Date();

    @Transient
    private String captchaToken;

    // --- Relationships ---

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-bookings")
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "user-rentals")
    private List<EquipmentRental> equipmentRentals = new ArrayList<>();

    // 🟢 Sports the user is a member of
    @ManyToMany(mappedBy = "members")
    @JsonIgnore
    private List<Sport> sports = new ArrayList<>();

    // 🟢 Sports the user coordinates
    @OneToMany(mappedBy = "coordinator")
    @JsonIgnore
    private List<Sport> coordinatingSports = new ArrayList<>();

    // Optional health profile
    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonManagedReference(value = "user-health")
    private HealthProfile healthProfile;
}
