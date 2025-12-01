package com.SportsSpherePortal.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String sportType;

    private LocalDate date;

    private LocalTime time;

    private String venue;

    private String registrationLink;

    // Created by user (admin)
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
}