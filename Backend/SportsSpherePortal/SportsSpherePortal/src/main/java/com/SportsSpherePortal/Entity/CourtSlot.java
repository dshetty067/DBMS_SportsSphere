package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "court_slots")
public class CourtSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "facility_id", nullable = false)
    @JsonBackReference(value = "facility-slots")
    private Facility facility;

    @Temporal(TemporalType.DATE)
    private Date date;

    @Column(name = "start_time")
    private String startTime;

    @Column(name="amount")
    private Double amount;

    @Column(name = "end_time")
    private String endTime;

    private String status; // "available" or "booked"

    @OneToMany(mappedBy = "slot", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Booking> bookings = new ArrayList<>();

    @Column(name = "created_at")
    private Date createdAt = new Date();
}