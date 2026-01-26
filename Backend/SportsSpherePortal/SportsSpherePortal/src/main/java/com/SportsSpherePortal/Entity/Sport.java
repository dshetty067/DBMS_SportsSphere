package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sports")
public class Sport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "is_active")
    private boolean isActive = true;

    // Coordinator of the sport
    @ManyToOne
    @JoinColumn(name = "coordinator_id")
    private User coordinator;

    // Members of this sport
    @ManyToMany
    @JoinTable(
            name = "sport_members",
            joinColumns = @JoinColumn(name = "sport_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> members = new ArrayList<>();

    // Facilities under this sport
    @OneToMany(mappedBy = "sport", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "sport-facilities")
    private List<Facility> facilities = new ArrayList<>();

    // Announcements for this sport
    @OneToMany(mappedBy = "sport", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "sport-announcements")
    private List<Announcement> announcements = new ArrayList<>();

}
