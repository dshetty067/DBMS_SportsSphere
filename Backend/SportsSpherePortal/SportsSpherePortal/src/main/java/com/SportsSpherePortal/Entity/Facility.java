package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "facilities")
public class Facility {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String sportsType;
    private String location;
    @Column(length = 500)
    private String description;
    @Column(name = "is_active")
    private boolean isActive = true;

    @ManyToOne
    @JoinColumn(name = "coordinator_id")

    private User coordinator;

    @ManyToMany
    @JoinTable(
            name = "facility_members",
            joinColumns = @JoinColumn(name = "facility_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )

    private List<User> members = new ArrayList<>();


    // --- Relationships ---
    @OneToMany(mappedBy = "facility", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "facility-slots")
    private List<CourtSlot> slots = new ArrayList<>();

    @OneToMany(mappedBy = "facility", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "facility-bookings")
    private List<Booking> bookings = new ArrayList<>();

    // announcements for this facility (optional, mapped)
    @OneToMany(mappedBy = "facility", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "facility-announcements")
    private List<Announcement> announcements = new ArrayList<>();

}
