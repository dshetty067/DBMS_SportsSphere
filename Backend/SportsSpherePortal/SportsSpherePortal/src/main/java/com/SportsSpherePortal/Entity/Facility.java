package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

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

    @Column(nullable = false)
    private String name;

    private String location;

    @Column(length = 500)
    private String description;

    @Column(name = "is_active")
    private boolean isActive = true;

    // 🔑 Foreign Key to Sport
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    @JsonBackReference(value = "sport-facilities")
    private Sport sport;

    // ADD THIS METHOD:
    @JsonProperty("sportId") // This ensures "sportId" appears in your JSON
    public Long get_SportId() {
        return sport != null ? sport.getId() : null;
    }

    // Court slots for facility
    @OneToMany(mappedBy = "facility", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "facility-slots")
    private List<CourtSlot> slots = new ArrayList<>();

    // Bookings for facility
    @OneToMany(mappedBy = "facility", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "facility-bookings")
    private List<Booking> bookings = new ArrayList<>();
}
