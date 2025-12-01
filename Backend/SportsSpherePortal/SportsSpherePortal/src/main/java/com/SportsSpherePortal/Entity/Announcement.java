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
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // facility the announcement belongs to
    @ManyToOne
    @JoinColumn(name = "facility_id", nullable = false)
    @JsonBackReference(value = "facility-announcements")
    private Facility facility;


    // sender (coordinator or admin)
    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    private String title;

    @Column(length = 2000)
    private String message;

    @Column(name = "created_at")
    private Date createdAt = new Date();
}
